// Bare-bones client for the BetterApas API. The JWT is kept in localStorage and sent on every request.
const $ = (id) => document.getElementById(id);
let token = localStorage.getItem("token");

// Headings for each group of required classes come from the backend (each college names its own),
// e.g. "Prerequisites", "Carlson Required Classes 1", "CSE Required Classes"
function categoryName(r, cat) {
  return (r.categoryNames && r.categoryNames[cat]) || "Category " + (cat + 1);
}

async function api(path, options = {}) {
  const headers = { "Content-Type": "application/json" };
  if (token) headers.Authorization = "Bearer " + token;
  const res = await fetch(path, { ...options, headers });
  if (res.status === 401 && token) { logout(); throw new Error("Session expired, please log in again"); }
  const body = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(body.message || "Request failed (" + res.status + ")");
  return body;
}

// Saves a change and redraws the numbers from the server's answer.
// When several saves overlap (e.g. ticking boxes quickly), the server may process them in any order,
// so no single answer is guaranteed to be the newest state. In that case, wait until all of them have
// finished and then load the real state once. A save on its own just uses its own answer.
let savesInFlight = 0;
let savesOverlapped = false;
async function save(path, method, body) {
  savesInFlight++;
  if (savesInFlight > 1) savesOverlapped = true;
  let view, error;
  try {
    view = await api(path, { method, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch (e) { error = e; }
  savesInFlight--;
  if (savesInFlight === 0) {
    if (savesOverlapped || error) {
      savesOverlapped = false;
      try {
        const fresh = await api("/api/requirements");
        if (savesInFlight === 0) renderSummary(fresh); // a newer save started meanwhile: it will redraw
      } catch (_) { /* the error below is the one to show */ }
    } else {
      renderSummary(view);
    }
  }
  if (error) throw error;
  return view;
}

function showMessage(text) { $("message").textContent = text || ""; }

function formData(form) { return Object.fromEntries(new FormData(form)); }

function el(tag, text, className) {
  const node = document.createElement(tag);
  if (text !== undefined) node.textContent = text;
  if (className) node.className = className;
  return node;
}

async function handleAuth(event, path) {
  event.preventDefault();
  showMessage("");
  try {
    const body = formData(event.target);
    delete body.college; // only used to pick the major; the server works out the college from the major
    const data = await api(path, { method: "POST", body: JSON.stringify(body) });
    token = data.token;
    localStorage.setItem("token", token);
    event.target.reset();
    location.hash = "welcome"; // always land on the welcome page after logging in
    await showApp();
  } catch (e) { showMessage(e.message); }
}

function logout() {
  token = null;
  localStorage.removeItem("token");
  $("app-view").hidden = true;
  $("auth-view").hidden = false;
  history.replaceState(null, "", location.pathname); // drop the #page from the URL
}

// ---- Pages: #welcome, #courses, #remaining ----
const PAGES = ["welcome", "courses", "remaining", "next", "ap"];
let previousPage = "welcome"; // where the AP page's Back link goes

function currentPage() {
  const page = location.hash.slice(1);
  return PAGES.includes(page) ? page : "welcome";
}

async function showPage() {
  if (!token) return;
  const page = currentPage();
  showMessage("");
  // remaining is built from fresh data, since the courses page saves straight to the server
  if (page === "remaining" || page === "next") {
    try {
      const r = await api("/api/requirements");
      if (page === "remaining") renderRemaining(r); else renderNext(r);
    } catch (e) { showMessage(e.message); }
  }
  if (page === "ap") renderAp();
  const shown = PAGES.find((p) => !$("page-" + p).hidden);
  if (shown && shown !== "ap" && page === "ap") previousPage = shown;
  PAGES.forEach((p) => { $("page-" + p).hidden = p !== page; });
  window.scrollTo(0, 0);
}

// ---- Courses page ----

// A checkbox that saves when clicked. onToggle(checked) must return a promise; if it fails the box is flipped back.
function saveBox(checked, onToggle) {
  const box = el("input");
  box.type = "checkbox";
  box.checked = checked;
  box.addEventListener("change", () => {
    showMessage("");
    onToggle(box.checked).catch((e) => { box.checked = !box.checked; showMessage(e.message); });
  });
  return box;
}

// A fieldset of checkboxes. items: [{label, completed}]. onToggle(index, checked) must return a promise.
// Courses can also have prereq (text, "" = none) and prereqDone; then a prerequisites line with its own
// "Done" box is shown under the course, saved through onPrereqToggle(index, checked).
function checklist(title, items, onToggle, onPrereqToggle) {
  const fieldset = el("fieldset");
  fieldset.append(el("legend", title));
  items.forEach((item, i) => {
    const label = el("label");
    label.append(saveBox(item.completed, (done) => onToggle(i, done)), " " + item.label);
    if (item.prereq === undefined) { fieldset.append(label); return; }

    const course = el("div", "", "course");
    const prereq = el("div", "", "prereq");
    if (item.prereq) {
      const doneLabel = el("label");
      doneLabel.append(saveBox(item.prereqDone, (done) => onPrereqToggle(i, done)), " Done");
      prereq.append("Prerequisites: " + item.prereq, doneLabel);
    } else {
      prereq.append("Prerequisites: none");
    }
    course.append(label, prereq);
    fieldset.append(course);
  });
  return fieldset;
}

// Draws everything on the courses page, including checkboxes. Used on load and after switching major.
function renderCourses(r) {
  current = { college: r.collegeName, major: r.majorName };
  showCurrentMajor();

  const container = $("requirements");
  container.replaceChildren();
  r.reqCourses.forEach((courses, cat) => {
    const items = courses.map((label, i) => ({
      label, completed: r.coursesCompleted[cat][i] === 1,
      prereq: r.reqPrereqs[cat][i], prereqDone: r.prereqsCompleted[cat][i] === 1,
    }));
    container.append(checklist(categoryName(r, cat), items,
      (i, done) => save(`/api/requirements/courses/${cat}/${i}?completed=${done}`, "PUT"),
      (i, done) => save(`/api/requirements/prereqs/${cat}/${i}?completed=${done}`, "PUT")));
  });
  const majorItems = r.majorCourses.map((label, i) => ({
    label, completed: r.majCoursesCompleted[i] === 1,
    prereq: r.majorPrereqs[i], prereqDone: r.majPrereqsCompleted[i] === 1,
  }));
  container.append(checklist(r.majorName + " Specific Courses", majorItems,
    (i, done) => save(`/api/requirements/major-courses/${i}?completed=${done}`, "PUT"),
    (i, done) => save(`/api/requirements/major-prereqs/${i}?completed=${done}`, "PUT")));

  const genEd = $("gen-ed");
  genEd.replaceChildren();
  genEdGroups(r).forEach((group) => {
    const fieldset = checklist(group.title, group.items,
      (i, done) => save(`/api/requirements/gen-ed/${group.items[i].key}?completed=${done}`, "PUT"));
    if (group.rule) fieldset.insertBefore(el("p", group.rule, "muted"), fieldset.children[1]);
    const status = el("p", "", "requirement-status");
    status.id = "status-" + group.id;
    fieldset.append(status);
    genEd.append(fieldset);
  });

  $("transfer-form").credits.value = r.transferCredits;
  $("elective-form").credits.value = r.courseElecCredits;
  renderSummary(r);
}

function genEdGroups(r) {
  return [
    { id: "diversified", title: "Diversified Core", items: r.diversifiedCore, complete: r.diversifiedCoreComplete },
    { id: "thematic", title: "Thematic Core", items: r.thematicCore, complete: r.thematicCoreComplete,
      rule: "Race, Power, and Justice in the United States is required, plus any " + r.otherThemesRequired + " of the other 4." },
    { id: "writing", title: "Writing Intensive", items: r.writingRequirements, complete: r.writingComplete },
  ];
}

// Thematic core: what's still needed, e.g. "Race, Power, and Justice + 1 more theme"
function thematicNeeds(r) {
  const [rpj, ...others] = r.thematicCore;
  const othersLeft = Math.max(0, r.otherThemesRequired - others.filter((t) => t.completed).length);
  const needs = [];
  if (!rpj.completed) needs.push("Race, Power, and Justice in the United States");
  if (othersLeft > 0) needs.push(othersLeft + " more of: " + others.filter((t) => !t.completed).map((t) => t.label).join(", "));
  return needs;
}

// Redraws the numbers and statuses (not the checkboxes) from a server response.
function renderSummary(r) {
  $("remaining-credits").textContent = r.remainingCredits;
  $("total-credits").textContent = r.totalCreditsRequired;
  $("credit-breakdown").textContent =
    "Earned: " + r.checkedCourseCredits + " from checked courses · " +
    r.otherClassCredits + " from other classes · " +
    r.transferCredits + " transfer/PSEO/AP";
  $("prereq-status").textContent =
    "Prerequisites done for " + r.prereqCoursesDone + " of " + r.prereqCoursesTotal + " courses that have them.";

  const list = $("taken-courses");
  list.replaceChildren();
  if (r.takenCourses.length === 0) list.append(el("li", "None added yet", "muted"));
  r.takenCourses.forEach((course) => {
    const li = el("li", course.name + " — " + course.credits + " credit" + (course.credits === 1 ? "" : "s"));
    const remove = el("button", "Remove");
    remove.type = "button";
    remove.addEventListener("click", () => {
      showMessage("");
      remove.disabled = true;
      save(`/api/requirements/taken-courses/${course.id}`, "DELETE")
        .catch((e) => { remove.disabled = false; showMessage(e.message); });
    });
    li.append(remove);
    list.append(li);
  });

  genEdGroups(r).forEach((group) => {
    const status = $("status-" + group.id);
    if (!status) return;
    const left = group.id === "thematic" ? thematicNeeds(r).join("; ") : group.items.filter((i) => !i.completed).length + " left";
    status.textContent = group.complete ? "Complete ✓" : "Still needed: " + left;
    status.className = "requirement-status" + (group.complete ? " done" : "");
  });
}

// Small number forms (transfer credits, elective credits): PUT {credits: n}
function numberForm(formId, path) {
  $(formId).addEventListener("submit", async (event) => {
    event.preventDefault();
    showMessage("");
    const form = event.target;
    const status = form.querySelector(".status");
    status.textContent = "";
    try {
      await save(path, "PUT", { credits: Number(form.credits.value) });
      status.textContent = "Saved";
    } catch (e) { showMessage(e.message); }
  });
}

async function addTakenCourse(event) {
  event.preventDefault();
  showMessage("");
  const form = event.target;
  try {
    await save("/api/requirements/taken-courses", "POST", { name: form.name.value, credits: Number(form.credits.value) });
    form.reset();
    form.name.focus();
  } catch (e) { showMessage(e.message); }
}

// ---- Remaining page ----

function renderRemaining(r) {
  const container = $("remaining");
  container.replaceChildren();

  // Each course still to take, marked with whether its prerequisites are done
  const ready = (prereq, done) => !prereq ? "no prerequisites" : done ? "prerequisites done ✓" : "prerequisites not done yet";
  const groups = r.reqCourses.map((courses, cat) => ({
    title: categoryName(r, cat),
    left: courses.map((c, i) => ({ c, i })).filter(({ i }) => r.coursesCompleted[cat][i] !== 1)
      .map(({ c, i }) => c + " — " + ready(r.reqPrereqs[cat][i], r.prereqsCompleted[cat][i] === 1)),
  }));
  groups.push({
    title: r.majorName + " Specific Courses",
    left: r.majorCourses.map((c, i) => ({ c, i })).filter(({ i }) => r.majCoursesCompleted[i] !== 1)
      .map(({ c, i }) => c + " — " + ready(r.majorPrereqs[i], r.majPrereqsCompleted[i] === 1)),
  });

  const courseCount = groups.reduce((n, g) => n + g.left.length, 0);

  const summary = el("ul");
  [
    "Total credits remaining: " + r.remainingCredits + " of " + r.totalCreditsRequired,
    "Elective credits remaining: " + r.courseElecCredits,
    "Required major courses left: " + courseCount,
    "Prerequisites done: " + r.prereqCoursesDone + " of " + r.prereqCoursesTotal + " courses that have them",
  ].forEach((text) => summary.append(el("li", text)));
  container.append(summary);

  const listSection = (title, items) => {
    container.append(el("h3", title));
    if (items.length === 0) { container.append(el("p", "All done ✓", "done")); return; }
    const list = el("ul");
    items.forEach((text) => list.append(el("li", text)));
    container.append(list);
  };

  groups.forEach((g) => listSection(g.title, g.left));

  container.append(el("h2", "Liberal Education"));
  listSection("Diversified Core", r.diversifiedCore.filter((i) => !i.completed).map((i) => i.label));
  listSection("Thematic Core", r.thematicCoreComplete ? [] : thematicNeeds(r));
  listSection("Writing Intensive", r.writingRequirements.filter((i) => !i.completed).map((i) => i.label));
}

// ---- Potential Classes For Next Semester page ----

// Every required course in the user's lists, with its group, prerequisites and checkbox states
function allCourses(r) {
  const courses = [];
  r.reqCourses.forEach((list, cat) => list.forEach((name, i) => courses.push({
    group: categoryName(r, cat), name, prereq: r.reqPrereqs[cat][i],
    taken: r.coursesCompleted[cat][i] === 1, prereqDone: r.prereqsCompleted[cat][i] === 1,
  })));
  r.majorCourses.forEach((name, i) => courses.push({
    group: r.majorName + " Specific Courses", name, prereq: r.majorPrereqs[i],
    taken: r.majCoursesCompleted[i] === 1, prereqDone: r.majPrereqsCompleted[i] === 1,
  }));
  return courses;
}

// Not taken yet, and prerequisites either done or none
function renderNext(r) {
  const container = $("next-classes");
  container.replaceChildren();
  const remaining = allCourses(r).filter((c) => !c.taken);
  const ready = remaining.filter((c) => !c.prereq || c.prereqDone);
  const credits = ready.reduce((sum, c) => sum + Number((c.name.match(/:\s*(\d+)\s*$/) || [0, 0])[1]), 0);

  const summary = el("ul");
  [
    ready.length + " class" + (ready.length === 1 ? "" : "es") + " you can take (" + credits + " credits)",
    (remaining.length - ready.length) + " more still waiting on prerequisites",
  ].forEach((text) => summary.append(el("li", text)));
  container.append(summary);

  if (ready.length === 0) {
    container.append(el("p", remaining.length === 0
      ? "You've checked off every required course ✓"
      : "None yet. On the courses page, check \"Done\" next to the prerequisites you've completed.", "muted"));
    return;
  }
  // grouped in the same order as the courses page
  [...new Set(ready.map((c) => c.group))].forEach((group) => {
    container.append(el("h3", group));
    const list = el("ul");
    ready.filter((c) => c.group === group).forEach((c) => {
      const li = el("li", c.name);
      li.append(el("div", c.prereq ? "Prerequisites: " + c.prereq + " ✓" : "No prerequisites", "prereq-flag"));
      list.append(li);
    });
    container.append(list);
  });
}

async function showApp() {
  const [me, reqs] = await Promise.all([api("/api/users/me"), api("/api/requirements")]);
  $("user-email").textContent = me.email;
  renderCourses(reqs);
  $("auth-view").hidden = true;
  $("app-view").hidden = false;
  await showPage();
}

// ---- College -> major selection ----
// colleges: [{name: "Carlson", fullName: "Carlson School of Management", majors: ["Finance"]}, ...] from GET /api/colleges
let colleges = [];
let current = { college: null, major: null }; // the logged-in user's saved college and major

function majorsOf(collegeName) {
  const college = colleges.find((c) => c.name === collegeName);
  return college ? college.majors : [];
}

// Fill a major dropdown with one college's majors. With a placeholder, nothing is picked until the user chooses.
function fillMajors(select, collegeName, { placeholder = false } = {}) {
  const majors = majorsOf(collegeName);
  if (majors.length === 0) {
    select.replaceChildren(new Option("No majors available yet", ""));
    select.disabled = true;
    return;
  }
  const options = majors.map((m) => new Option(m, m));
  if (placeholder) options.unshift(new Option("Choose a major", ""));
  select.replaceChildren(...options);
  select.disabled = false;
}

async function loadColleges() {
  colleges = await api("/api/colleges");
  document.querySelectorAll(".college-select").forEach((select) => {
    select.replaceChildren(...colleges.map((c) => new Option(c.fullName, c.name)));
  });
  // register form: start on the first college that has a major
  const firstWithMajors = colleges.find((c) => c.majors.length > 0);
  if (firstWithMajors) $("register-college").value = firstWithMajors.name;
  updateRegisterMajors();
}

function updateRegisterMajors() {
  fillMajors($("register-major"), $("register-college").value);
  const none = $("register-major").disabled;
  $("register-form").querySelector("button").disabled = none;
}

// Courses page: show the saved college and major
function showCurrentMajor() {
  $("college-select").value = current.college;
  fillMajors($("major-select"), current.college);
  $("major-select").value = current.major;
  $("major-note").textContent = "";
}

// Courses page: picking a different college lists its majors; nothing is saved until a major is picked
function onCollegeChange() {
  const college = $("college-select").value;
  if (college === current.college) { showCurrentMajor(); return; }
  fillMajors($("major-select"), college, { placeholder: true });
  $("major-note").textContent = majorsOf(college).length === 0
    ? "The app doesn't support any majors in this college yet."
    : "Pick a major to switch.";
}

async function onMajorChange() {
  const major = $("major-select").value;
  if (!major || major === current.major) return;
  if (!confirm("Switch to " + major + "? Your major course checkmarks and elective credits will reset. " +
      "Liberal Education, other classes, and transfer credits are kept.")) {
    showCurrentMajor();
    return;
  }
  showMessage("");
  try {
    renderCourses(await api("/api/requirements/major", { method: "PUT", body: JSON.stringify({ major }) }));
  } catch (e) { showCurrentMajor(); showMessage(e.message); }
}

// ---- AP credit page (data from ap-credit.js) ----
let apRendered = false;
function renderAp() {
  if (apRendered) return;
  apRendered = true;
  const container = $("ap-credit");
  const intro = el("p");
  intro.append("For " + AP_CREDIT.appliesTo.charAt(0).toLowerCase() + AP_CREDIT.appliesTo.slice(1) +
    ". Only scores that earn credit are listed. \"3+\" means a 3 or higher earns the full award; " +
    "where scores earn different amounts, each score has its own row. Source: ");
  const link = el("a", "UMN Office of Admissions");
  link.href = AP_CREDIT.sourceUrl;
  link.target = "_blank";
  link.rel = "noopener";
  intro.append(link, ".");
  container.append(intro);

  const table = el("table", undefined, "ap-table");
  const head = el("tr");
  ["AP exam", "Score", "Credits", "Counts as", "Also fulfills"].forEach((h) => head.append(el("th", h)));
  table.append(head);
  AP_CREDIT.exams.forEach(({ exam, awards }) => {
    awards.forEach((award, i) => {
      const row = el("tr");
      if (i === 0) {
        const name = el("td", exam);
        name.rowSpan = awards.length;
        row.append(name);
      }
      row.append(el("td", award.score, "score"), el("td", String(award.credits), "credits"),
        el("td", award.courses), el("td", award.fulfills || "—"));
      table.append(row);
    });
  });
  const wrap = el("div", undefined, "table-wrap");
  wrap.append(table);
  container.append(wrap);

  const notes = el("ul", undefined, "muted");
  AP_CREDIT.notes.forEach((n) => notes.append(el("li", n)));
  container.append(notes);
}

$("login-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/login"));
$("register-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/register"));
$("logout").addEventListener("click", logout);
$("college-select").addEventListener("change", onCollegeChange);
$("major-select").addEventListener("change", onMajorChange);
$("register-college").addEventListener("change", updateRegisterMajors);
$("ap-back").addEventListener("click", (e) => { e.preventDefault(); location.hash = previousPage; });
$("taken-form").addEventListener("submit", addTakenCourse);
numberForm("transfer-form", "/api/requirements/transfer-credits");
numberForm("elective-form", "/api/requirements/elective-credits");
window.addEventListener("hashchange", showPage);

loadColleges()
  .then(() => { if (token) return showApp().catch((e) => { logout(); showMessage(e.message); }); })
  .catch((e) => showMessage("Couldn't load colleges: " + e.message));
