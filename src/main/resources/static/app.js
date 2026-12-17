// Bare-bones client for the BetterApas API. The JWT is kept in localStorage and sent on every request.
const $ = (id) => document.getElementById(id);
let token = localStorage.getItem("token");

// Course codes contain a space ("ACCT 5101"), so they're encoded when they go in a URL
const courseUrl = (kind, code, checked) =>
  `/api/requirements/${kind}/${encodeURIComponent(code)}?completed=${checked}`;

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
    delete body.college; // only used to pick majors; the server works out the college from them
    delete body.majors;
    if (path.endsWith("/register")) {
      body.majors = checkedMajors($("register-majors"));
      if (body.majors.length === 0) throw new Error("Pick at least one major");
    }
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

// A fieldset of plain checkboxes (Liberal Education). items: [{label, completed}].
// onToggle(index, checked) must return a promise.
function checklist(title, items, onToggle) {
  const fieldset = el("fieldset");
  fieldset.append(el("legend", title));
  items.forEach((item, i) => {
    const label = el("label");
    label.append(saveBox(item.completed, (done) => onToggle(i, done)), " " + item.label);
    fieldset.append(label);
  });
  return fieldset;
}

// One required course: the big "taken" box, and under it the prerequisites with the small "done" box.
// The small box's state is filled in by updateCourses(), which also runs after every save, because
// checking one course can automatically meet another course's prerequisites.
function courseRow(course) {
  const row = el("div", "", "course");
  row.dataset.code = course.code;
  const label = el("label");
  const taken = saveBox(course.completed, (done) => save(courseUrl("courses", course.code, done), "PUT"));
  taken.classList.add("taken-box");
  label.append(taken, " " + course.label);
  row.append(label, el("div", "", "substituted"));

  const prereq = el("div", "", "prereq");
  if (course.hasPrereqs) {
    const doneLabel = el("label");
    const box = saveBox(false, (done) => save(courseUrl("prereqs", course.code, done), "PUT"));
    box.classList.add("prereq-box");
    doneLabel.append(box, el("span", "", "prereq-label"));
    prereq.append("Prerequisites: " + course.prereqText, doneLabel, el("div", "", "still-needed"));
  } else {
    prereq.append("Prerequisites: none");
  }
  row.append(prereq);
  return row;
}

// Draws everything on the courses page, including checkboxes. Used on load and after switching major.
function renderCourses(r) {
  current = { college: r.collegeName, majors: r.majorNames };
  showCurrentMajor();

  const container = $("requirements");
  container.replaceChildren();
  r.groups.forEach((group) => {
    const fieldset = el("fieldset");
    fieldset.append(el("legend", group.name));
    group.courses.forEach((course) => fieldset.append(courseRow(course)));
    container.append(fieldset);
  });
  renderSubstitutions(r);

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
  updateCourses(r);
  updateSubstitutions(r);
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

// Sets every course's boxes from a server response. A course can be in two groups (shown twice), so this
// updates every row with that code.
function updateCourses(r) {
  r.groups.forEach((group) => group.courses.forEach((course) => {
    document.querySelectorAll(`#requirements .course[data-code="${course.code}"]`).forEach((row) => {
      const taken = row.querySelector(".taken-box");
      taken.checked = course.completed;
      // done by substitution: checked and locked (uncheck a replacement class to undo it)
      taken.disabled = !!course.substitutedBy;
      row.querySelector(".substituted").textContent = course.substitutedBy ? "Done by substitution: " + course.substitutedBy : "";
      const box = row.querySelector(".prereq-box");
      if (!box) return;
      box.checked = course.prereqsDone;
      // met automatically: shown checked and locked (it unlocks again if you uncheck the courses it needs)
      box.disabled = course.prereqsAuto;
      row.querySelector(".prereq-label").textContent = course.prereqsAuto ? " Done (automatic)" : " Done";
      const needed = row.querySelector(".still-needed");
      // not shown once the course is taken: by then it doesn't matter
      needed.textContent = !course.completed && !course.prereqsDone && course.prereqsStillNeeded.length
        ? "Still need: " + course.prereqsStillNeeded.join("; ") : "";
    });
  }));
}

// The Class Substitutes box: each required class that can be replaced, and under it one box per way to
// replace it, with a checkbox per class. Checking every class in a box completes the required class.
// Box states are filled in by updateSubstitutions(), which runs after every save.
function renderSubstitutions(r) {
  $("substitutions-section").hidden = r.substitutions.length === 0;
  const list = $("substitutions");
  list.replaceChildren();
  r.substitutions.forEach((sub) => {
    const item = el("li", "", "substitution");
    item.dataset.code = sub.code;
    const title = el("div", "", "substitution-title");
    title.append(el("strong", sub.label), el("span", "", "substitution-status"));
    item.append(title);
    sub.options.forEach((option, i) => {
      if (i > 0) item.append(el("div", "or", "substitute-or"));
      const box = el("div", "", "substitute-option");
      option.courses.forEach((course) => {
        const label = el("label");
        const check = saveBox(course.completed, (done) => save(courseUrl("courses", course.code, done), "PUT"));
        check.classList.add("sub-box");
        check.dataset.code = course.code;
        label.append(check, " " + course.label);
        box.append(label);
      });
      item.append(box);
    });
    list.append(item);
  });
  updateSubstitutions(r);
}

function updateSubstitutions(r) {
  r.substitutions.forEach((sub) => {
    const item = document.querySelector(`#substitutions .substitution[data-code="${sub.code}"]`);
    if (!item) return;
    item.querySelector(".substitution-status").textContent = sub.done ? " ✓ Checked off by substitution" : "";
    item.classList.toggle("done", sub.done);
    item.querySelectorAll(".substitute-option").forEach((box, i) => {
      box.classList.toggle("met", sub.options[i].met);
      box.querySelectorAll(".sub-box").forEach((check, j) => { check.checked = sub.options[i].courses[j].completed; });
    });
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
  const ready = (c) => !c.hasPrereqs ? "no prerequisites"
    : c.prereqsDone ? "prerequisites done ✓" : "prerequisites not done yet";
  const groups = r.groups.map((g) => ({
    title: g.name,
    left: g.courses.filter((c) => !c.completed).map((c) => c.label + " — " + ready(c)),
  }));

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

// Every required course in the user's lists, once each (a course can be in two groups), with its group
function allCourses(r) {
  const seen = new Set();
  return r.groups.flatMap((g) => g.courses.map((c) => ({ ...c, group: g.name })))
    .filter((c) => !seen.has(c.code) && seen.add(c.code));
}

// Not taken yet, and prerequisites either done or none
function renderNext(r) {
  const container = $("next-classes");
  container.replaceChildren();
  const remaining = allCourses(r).filter((c) => !c.completed);
  const ready = remaining.filter((c) => c.prereqsDone);
  const credits = ready.reduce((sum, c) => sum + c.credits, 0);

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
      const li = el("li", c.label);
      li.append(el("div", !c.hasPrereqs ? "No prerequisites"
        : "Prerequisites: " + c.prereqText + (c.prereqsAuto ? " ✓ (automatic)" : " ✓"), "prereq-flag"));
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

// ---- College -> majors selection ----
// colleges: [{name: "Carlson", fullName: "Carlson School of Management", majors: ["Accounting", "Finance"]}, ...]
// from GET /api/colleges. A user picks one college, then one or more of its majors.
let colleges = [];
let current = { college: null, majors: [] }; // the logged-in user's saved college and majors

function majorsOf(collegeName) {
  const college = colleges.find((c) => c.name === collegeName);
  return college ? college.majors : [];
}

// Fill a box with one checkbox per major in a college. Returns false if the college has no majors yet.
function fillMajorBoxes(container, collegeName, checked, onChange) {
  const majors = majorsOf(collegeName);
  if (majors.length === 0) {
    container.replaceChildren(el("span", "No majors available yet", "muted"));
    return false;
  }
  container.replaceChildren(...majors.map((major) => {
    const label = el("label");
    const box = el("input");
    box.type = "checkbox";
    box.value = major;
    box.checked = checked.includes(major);
    if (onChange) box.addEventListener("change", () => onChange(box));
    label.append(box, " " + major);
    return label;
  }));
  return true;
}

function checkedMajors(container) {
  return [...container.querySelectorAll("input:checked")].map((box) => box.value);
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

// register form: a new college's majors start unchecked, except when it only has one
function updateRegisterMajors() {
  const majors = majorsOf($("register-college").value);
  const any = fillMajorBoxes($("register-majors"), $("register-college").value, majors.length === 1 ? majors : []);
  $("register-form").querySelector("button").disabled = !any;
}

// Courses page: show the saved college and majors
function showCurrentMajor() {
  $("college-select").value = current.college;
  fillMajorBoxes($("major-boxes"), current.college, current.majors, onMajorToggle);
  $("major-note").textContent = "";
}

// Courses page: picking a different college lists its majors unchecked; nothing is saved until one is checked
function onCollegeChange() {
  const college = $("college-select").value;
  if (college === current.college) { showCurrentMajor(); return; }
  const any = fillMajorBoxes($("major-boxes"), college, [], onMajorToggle);
  $("major-note").textContent = any
    ? "Check a major to switch to this college. Your majors have to be in the same college."
    : "The app doesn't support any majors in this college yet.";
}

// Courses page: every check or uncheck saves the new set of majors
async function onMajorToggle(box) {
  const college = $("college-select").value;
  const majors = checkedMajors($("major-boxes"));
  if (majors.length === 0) {
    box.checked = true;
    $("major-note").textContent = "You need at least one major. Check another one first to switch.";
    return;
  }
  if (college !== current.college && !confirm("Switch to " + majors.join(" and ") + "? Your elective credits " +
      "reset to the new majors' number. Course checkmarks, Liberal Education, other classes, and transfer " +
      "credits are kept.")) {
    box.checked = false;
    return;
  }
  showMessage("");
  try {
    renderCourses(await api("/api/requirements/majors", { method: "PUT", body: JSON.stringify({ majors }) }));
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
$("register-college").addEventListener("change", updateRegisterMajors);
$("ap-back").addEventListener("click", (e) => { e.preventDefault(); location.hash = previousPage; });
$("taken-form").addEventListener("submit", addTakenCourse);
numberForm("transfer-form", "/api/requirements/transfer-credits");
numberForm("elective-form", "/api/requirements/elective-credits");
window.addEventListener("hashchange", showPage);

loadColleges()
  .then(() => { if (token) return showApp().catch((e) => { logout(); showMessage(e.message); }); })
  .catch((e) => showMessage("Couldn't load colleges: " + e.message));
