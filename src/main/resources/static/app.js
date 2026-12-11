// Bare-bones client for the BetterApas API. The JWT is kept in localStorage and sent on every request.
const $ = (id) => document.getElementById(id);
let token = localStorage.getItem("token");

const CATEGORY_NAMES = ["Prerequisites", "College Specific Courses 1", "College Specific Courses 2", "Additional Coursework"];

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
    const data = await api(path, { method: "POST", body: JSON.stringify(formData(event.target)) });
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
const PAGES = ["welcome", "courses", "remaining"];

function currentPage() {
  const page = location.hash.slice(1);
  return PAGES.includes(page) ? page : "welcome";
}

async function showPage() {
  if (!token) return;
  const page = currentPage();
  showMessage("");
  // remaining is built from fresh data, since the courses page saves straight to the server
  if (page === "remaining") {
    try { renderRemaining(await api("/api/requirements")); } catch (e) { showMessage(e.message); }
  }
  PAGES.forEach((p) => { $("page-" + p).hidden = p !== page; });
  window.scrollTo(0, 0);
}

// ---- Courses page ----

// A fieldset of checkboxes. items: [{label, completed}]. onToggle(index, checked) must return a promise;
// if it fails the box is flipped back.
function checklist(title, items, onToggle) {
  const fieldset = el("fieldset");
  fieldset.append(el("legend", title));
  items.forEach((item, i) => {
    const label = el("label");
    const box = el("input");
    box.type = "checkbox";
    box.checked = item.completed;
    box.addEventListener("change", () => {
      showMessage("");
      onToggle(i, box.checked).catch((e) => { box.checked = !box.checked; showMessage(e.message); });
    });
    label.append(box, " " + item.label);
    fieldset.append(label);
  });
  return fieldset;
}

// Draws everything on the courses page, including checkboxes. Used on load and after switching major.
function renderCourses(r) {
  $("major-select").value = r.majorName;
  $("major-select").dataset.current = r.majorName;

  const container = $("requirements");
  container.replaceChildren();
  r.reqCourses.forEach((courses, cat) => {
    const items = courses.map((label, i) => ({ label, completed: r.coursesCompleted[cat][i] === 1 }));
    container.append(checklist(CATEGORY_NAMES[cat] || "Category " + (cat + 1), items,
      (i, done) => save(`/api/requirements/courses/${cat}/${i}?completed=${done}`, "PUT")));
  });
  const majorItems = r.majorCourses.map((label, i) => ({ label, completed: r.majCoursesCompleted[i] === 1 }));
  container.append(checklist(r.majorName + " Specific Courses", majorItems,
    (i, done) => save(`/api/requirements/major-courses/${i}?completed=${done}`, "PUT")));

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

  const groups = r.reqCourses.map((courses, cat) => ({
    title: CATEGORY_NAMES[cat] || "Category " + (cat + 1),
    left: courses.filter((_, i) => r.coursesCompleted[cat][i] !== 1),
  }));
  groups.push({
    title: r.majorName + " Specific Courses",
    left: r.majorCourses.filter((_, i) => r.majCoursesCompleted[i] !== 1),
  });

  const courseCount = groups.reduce((n, g) => n + g.left.length, 0);

  const summary = el("ul");
  [
    "Total credits remaining: " + r.remainingCredits + " of " + r.totalCreditsRequired,
    "Elective credits remaining: " + r.courseElecCredits,
    "Required major courses left: " + courseCount,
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

async function showApp() {
  const [me, reqs] = await Promise.all([api("/api/users/me"), api("/api/requirements")]);
  $("user-email").textContent = me.email;
  renderCourses(reqs);
  $("auth-view").hidden = true;
  $("app-view").hidden = false;
  await showPage();
}

// Fill every major dropdown with the majors the backend supports
async function loadMajors() {
  const majors = await api("/api/majors");
  document.querySelectorAll(".major-select").forEach((select) => {
    select.replaceChildren(...majors.map((m) => new Option(m, m)));
  });
}

async function changeMajor(event) {
  const select = event.target;
  const previous = select.dataset.current;
  if (!confirm("Switch to " + select.value + "? Your major course checkmarks and elective credits will reset. " +
      "Liberal Education, other classes, and transfer credits are kept.")) {
    select.value = previous;
    return;
  }
  showMessage("");
  try {
    renderCourses(await api("/api/requirements/major", { method: "PUT", body: JSON.stringify({ major: select.value }) }));
  } catch (e) { select.value = previous; showMessage(e.message); }
}

$("login-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/login"));
$("register-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/register"));
$("logout").addEventListener("click", logout);
$("major-select").addEventListener("change", changeMajor);
$("taken-form").addEventListener("submit", addTakenCourse);
numberForm("transfer-form", "/api/requirements/transfer-credits");
numberForm("elective-form", "/api/requirements/elective-credits");
window.addEventListener("hashchange", showPage);

loadMajors()
  .then(() => { if (token) return showApp().catch((e) => { logout(); showMessage(e.message); }); })
  .catch((e) => showMessage("Couldn't load majors: " + e.message));
