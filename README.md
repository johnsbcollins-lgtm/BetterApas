# BetterApas

A degree-progress tracker for University of Minnesota Twin Cities students: a simpler, friendlier take on APAS.
Pick your college and majors, check off the courses you've taken, and see what's left, which prerequisites you've
met, and which classes you could take next semester.

## Features

- **Accounts:** sign up and log in with email and password (JWT authentication).
- **Colleges and majors:** pick a college, then one or more of its majors. When majors share courses, each course
  is listed once, under "Shared Courses".
  - Carlson School of Management: Finance, Accounting
  - College of Science and Engineering: Mechanical Engineering, Chemical Engineering, Mathematics, Computer Science
  - College of Food, Agricultural and Natural Resource Sciences: Applied Economics
  - College of Liberal Arts: listed, with no majors yet
- **Course checklist:** each required course has a "taken" box. Checked courses count toward your credits.
- **Prerequisites:** prerequisites are stored as links between courses. The prerequisites box checks itself once
  you've taken the courses it needs, or once a prerequisite that's just "student in this college" is met by your
  majors. You can still check it by hand for things the app can't verify, like placement tests. Courses you
  haven't taken show what they still need.
- **Credits:** total credits remaining (out of 120), with elective, transfer/PSEO/AP, and "other classes taken"
  credits.
- **Liberal Education:** the Diversified Core, Thematic Core and writing-intensive requirements.
- **What's left:** every requirement you haven't finished, on one page.
- **Potential Classes For Next Semester:** remaining courses whose prerequisites you've met.
- **AP credit:** a reference page for how AP scores count at UMN.

## Tech stack

- Java 21, Spring Boot 4, Spring Security (stateless JWT)
- Spring Data JPA / Hibernate with an H2 file database
- Flyway migrations: the course catalog (colleges, majors, courses, prerequisite links) lives in the database
- Plain HTML, CSS and JavaScript frontend, served by Spring Boot
- Gradle

## Getting started

You need JDK 21. The Gradle wrapper downloads everything else.

```bash
./gradlew bootRun
```

Then open http://localhost:8080 and create an account.

The database is stored in `data/` (gitignored). Flyway creates the tables and loads the course catalog on the first
start.

### Configuration

| Setting | Default | Notes |
| --- | --- | --- |
| `JWT_SECRET` | a development key | Set your own (32+ characters) for anything beyond local use. |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:file:./data/betterapas` | Point at a different database. |
| `SERVER_PORT` | `8080` | |

### Running the tests

```bash
./gradlew test
```

## Project layout

```
src/main/java/users/template/
  AuthFolder/       JWT and security configuration
  UserFolder/       registration and login
  MajorReqs/        course catalog, prerequisites, degree requirements and their API
src/main/resources/
  db/migration/     Flyway scripts: tables (V1), course catalog (V2), later changes (V3, V4, ...)
  static/           the frontend (index.html, app.js, style.css)
docs/
  catalog-sources.md   where each major's requirements came from in the UMN catalog
```

### Changing the course catalog

Courses, majors and prerequisites are data, not code. To change them, add a new migration in
`src/main/resources/db/migration` (for example `V5__add_marketing_major.sql`). Never edit a migration that has
already run. Note the catalog source in `docs/catalog-sources.md`.

## Coming soon

- **More majors:** more majors across the colleges, starting with the College of Liberal Arts.
- **Minors:** track minor requirements alongside your majors, with shared courses counted once.
- **Liberal Education suggestions from GopherGrades:** use GopherGrades grade data to suggest Liberal Education
  courses with high class averages, and the professors who give the highest averages for each one.
- **Professors to avoid:** for your required courses, flag professors whose sections have noticeably lower grade
  averages, so you can plan around them.

## Disclaimer

BetterApas is an independent student project, not affiliated with or endorsed by the University of Minnesota.
Requirements are transcribed from the UMN catalog and may be out of date. Always confirm with your official APAS
report and your academic advisor.
