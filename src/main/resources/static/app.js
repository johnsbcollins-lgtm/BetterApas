// Bare-bones client for the BetterApas API. The JWT is kept in localStorage and sent on every request.
const $ = (id) => document.getElementById(id);
let token = localStorage.getItem("token");

const CATEGORY_NAMES = ["Prerequisites", "College Courses 1", "College Courses 2", "Additional CourseWork"];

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
    await showApp();
  } catch (e) { showMessage(e.message); }
}

function logout() {
  token = null;
  localStorage.removeItem("token");
  $("app-view").hidden = true;
  $("auth-view").hidden = false;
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

loadMajors()
  .then(() => { if (token) return showApp().catch((e) => { logout(); showMessage(e.message); }); })
  .catch((e) => showMessage("Couldn't load majors: " + e.message));
