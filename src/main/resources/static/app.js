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

function showMessage(text) { $("message").textContent = text || ""; }

function formData(form) { return Object.fromEntries(new FormData(form)); }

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
  // remaining is built from fresh data, since checkboxes on the courses page save straight to the server
  if (page === "remaining") {
    try { renderRemaining(await api("/api/requirements")); } catch (e) { showMessage(e.message); }
  }
  PAGES.forEach((p) => { $("page-" + p).hidden = p !== page; });
  window.scrollTo(0, 0);
}

// Course strings end with ": <credits>", e.g. "FINA 3001 – Finance Fundamentals: 3"
function courseCredits(course) {
  const match = /:\s*(\d+)\s*$/.exec(course);
  return match ? Number(match[1]) : 0;
}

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
  const courseCreditSum = groups.reduce((n, g) => n + g.left.reduce((c, course) => c + courseCredits(course), 0), 0);

  const summary = document.createElement("ul");
  [
    "Total credits remaining: " + r.remainingCredits,
    "Elective credits remaining: " + r.courseElecCredits,
    "Required courses left: " + courseCount + " (" + courseCreditSum + " credits)",
  ].forEach((text) => {
    const li = document.createElement("li");
    li.textContent = text;
    summary.append(li);
  });
  container.append(summary);

  groups.forEach((g) => {
    const heading = document.createElement("h3");
    heading.textContent = g.title;
    container.append(heading);
    if (g.left.length === 0) {
      const done = document.createElement("p");
      done.className = "done";
      done.textContent = "All done ✓";
      container.append(done);
      return;
    }
    const list = document.createElement("ul");
    g.left.forEach((course) => {
      const li = document.createElement("li");
      li.textContent = course;
      list.append(li);
    });
    container.append(list);
  });
}

function checklist(title, courses, completed, onToggle) {
  const fieldset = document.createElement("fieldset");
  const legend = document.createElement("legend");
  legend.textContent = title;
  fieldset.append(legend);
  courses.forEach((course, i) => {
    const label = document.createElement("label");
    const box = document.createElement("input");
    box.type = "checkbox";
    box.checked = completed[i] === 1;
    box.addEventListener("change", () => onToggle(i, box.checked).catch((e) => { box.checked = !box.checked; showMessage(e.message); }));
    label.append(box, " " + course);
    fieldset.append(label);
  });
  return fieldset;
}

function renderRequirements(r) {
  $("major-select").value = r.majorName;
  $("major-select").dataset.current = r.majorName;
  const container = $("requirements");
  container.replaceChildren();
  r.reqCourses.forEach((courses, cat) => {
    container.append(checklist(CATEGORY_NAMES[cat] || "Category " + (cat + 1), courses, r.coursesCompleted[cat],
      (i, done) => api(`/api/requirements/courses/${cat}/${i}?completed=${done}`, { method: "PUT" })));
  });
  container.append(checklist(r.majorName + " Specific Courses", r.majorCourses, r.majCoursesCompleted,
    (i, done) => api(`/api/requirements/major-courses/${i}?completed=${done}`, { method: "PUT" })));
  const form = $("credits-form");
  form.remainingCredits.value = r.remainingCredits;
  form.electiveCredits.value = r.courseElecCredits;
}

async function saveCredits(event) {
  event.preventDefault();
  showMessage("");
  $("credits-status").textContent = "";
  const form = event.target;
  try {
    const r = await api("/api/requirements/credits", {
      method: "PUT",
      body: JSON.stringify({
        remainingCredits: Number(form.remainingCredits.value),
        electiveCredits: Number(form.electiveCredits.value),
      }),
    });
    form.remainingCredits.value = r.remainingCredits;
    form.electiveCredits.value = r.courseElecCredits;
    $("credits-status").textContent = "Saved";
  } catch (e) { showMessage(e.message); }
}

async function showApp() {
  const [me, reqs] = await Promise.all([api("/api/users/me"), api("/api/requirements")]);
  $("user-email").textContent = me.email;
  renderRequirements(reqs);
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
  if (!confirm("Switch to " + select.value + "? Your course checkmarks and elective credits will reset.")) {
    select.value = previous;
    return;
  }
  showMessage("");
  try {
    renderRequirements(await api("/api/requirements/major", { method: "PUT", body: JSON.stringify({ major: select.value }) }));
  } catch (e) { select.value = previous; showMessage(e.message); }
}

$("login-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/login"));
$("register-form").addEventListener("submit", (e) => handleAuth(e, "/api/auth/register"));
$("logout").addEventListener("click", logout);
$("credits-form").addEventListener("submit", saveCredits);
$("major-select").addEventListener("change", changeMajor);
window.addEventListener("hashchange", showPage);

loadMajors()
  .then(() => { if (token) return showApp().catch((e) => { logout(); showMessage(e.message); }); })
  .catch((e) => showMessage("Couldn't load majors: " + e.message));
