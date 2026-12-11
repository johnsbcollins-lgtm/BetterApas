-- V1: every table the app uses. Flyway runs this once on an empty database.
-- Never edit this file after it has run somewhere that matters; add V3__..., V4__... instead.

-- ---------- Course catalog (read-only reference data, loaded by V2) ----------

-- e.g. ('CSE', 'College of Science and Engineering', 2)
CREATE TABLE college (
    code          VARCHAR(20)  PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    display_order INTEGER      NOT NULL
);

-- e.g. ('Finance', 'Carlson', 8): a major belongs to one college
CREATE TABLE major (
    name             VARCHAR(100) PRIMARY KEY,
    college_code     VARCHAR(20)  NOT NULL REFERENCES college(code),
    -- elective credits a new student in this major starts with (each user then edits their own copy)
    elective_credits INTEGER      NOT NULL
);

-- e.g. ('ACCT 5111', 'Intermediate Accounting II', 2, 'ACCT 5101')
CREATE TABLE course (
    code        VARCHAR(20)  PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    credits     INTEGER      NOT NULL,
    -- prerequisites as the catalog words them, shown to the user; '' = none
    prereq_text VARCHAR(500) NOT NULL DEFAULT ''
);

-- A heading with a list of courses under it, e.g. "Carlson Required Classes 1".
-- Belongs to a college (every student in it sees the group) or to one major, never both.
CREATE TABLE requirement_group (
    id           BIGINT       PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    college_code VARCHAR(20)  REFERENCES college(code),
    major_name   VARCHAR(100) REFERENCES major(name),
    position     INTEGER      NOT NULL,
    CONSTRAINT group_has_one_owner CHECK ((college_code IS NULL) <> (major_name IS NULL))
);

-- Which courses are in which group, in display order. A course can be in several groups (e.g. MATH 1371
-- is in both Mechanical and Chemical Engineering).
CREATE TABLE group_course (
    group_id    BIGINT      NOT NULL REFERENCES requirement_group(id),
    course_code VARCHAR(20) NOT NULL REFERENCES course(code),
    position    INTEGER     NOT NULL,
    PRIMARY KEY (group_id, position),
    CONSTRAINT course_once_per_group UNIQUE (group_id, course_code)
);

-- Prerequisites as links between courses.
-- A course's links are split into numbered option groups: every group must be met (AND), and a group is met
-- by any one of its courses (OR). So FINA 3001 = (ACCT 2051) AND (BA 2051) AND (ECON 1101 OR ECON 1165) ...
-- required_code has no foreign key on purpose: some prerequisites (e.g. MATH 1031) aren't in the app's
-- course lists, but still count if the user adds them under "Other classes taken".
-- concurrent_ok = the catalog allows taking that course in the same semester.
CREATE TABLE prereq_link (
    id            BIGINT      PRIMARY KEY,
    course_code   VARCHAR(20) NOT NULL REFERENCES course(code),
    option_group  INTEGER     NOT NULL,
    required_code VARCHAR(20) NOT NULL,
    concurrent_ok BOOLEAN     NOT NULL
);

-- ---------- Users and their progress ----------

CREATE SEQUENCE user_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE users (
    id          BIGINT       PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255),
    email_token VARCHAR(255)
);

-- One row per user: their major and everything that isn't a per-course checkbox
CREATE SEQUENCE req_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE requirements (
    id                   BIGINT       PRIMARY KEY,
    user_id              BIGINT       NOT NULL UNIQUE REFERENCES users(id),
    major_name           VARCHAR(100) NOT NULL REFERENCES major(name),
    course_elec_credits  INTEGER      NOT NULL,
    transfer_credits     INTEGER      NOT NULL DEFAULT 0,
    -- Liberal Education: diversified core
    arts_humanity        BOOLEAN NOT NULL DEFAULT FALSE,
    bio_science_lab      BOOLEAN NOT NULL DEFAULT FALSE,
    hist_perspective     BOOLEAN NOT NULL DEFAULT FALSE,
    literature           BOOLEAN NOT NULL DEFAULT FALSE,
    math_think           BOOLEAN NOT NULL DEFAULT FALSE,
    phys_science_lab     BOOLEAN NOT NULL DEFAULT FALSE,
    social_science       BOOLEAN NOT NULL DEFAULT FALSE,
    -- Liberal Education: thematic core
    civ_life_ethics      BOOLEAN NOT NULL DEFAULT FALSE,
    race_pow_just        BOOLEAN NOT NULL DEFAULT FALSE,
    environment          BOOLEAN NOT NULL DEFAULT FALSE,
    global_perspec       BOOLEAN NOT NULL DEFAULT FALSE,
    tech_society         BOOLEAN NOT NULL DEFAULT FALSE,
    -- writing
    first_year_writing          BOOLEAN NOT NULL DEFAULT FALSE,
    general_writing             BOOLEAN NOT NULL DEFAULT FALSE,
    upper_division_writing      BOOLEAN NOT NULL DEFAULT FALSE,
    upper_division_writing_major BOOLEAN NOT NULL DEFAULT FALSE
);

-- One row per course a user has touched. Saved by course code, so switching majors keeps the boxes of any
-- course the new major also lists.
CREATE SEQUENCE user_course_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE user_course (
    id              BIGINT      PRIMARY KEY,
    requirements_id BIGINT      NOT NULL REFERENCES requirements(id),
    course_code     VARCHAR(20) NOT NULL REFERENCES course(code),
    -- the big box: I've taken this course
    completed       BOOLEAN     NOT NULL DEFAULT FALSE,
    -- the small box, checked by hand (the automatic check is worked out from prereq_link, never stored)
    prereqs_checked BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT one_row_per_course UNIQUE (requirements_id, course_code)
);

-- Classes taken that aren't in the major's lists (name + credits)
CREATE SEQUENCE taken_course_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE taken_courses (
    id              BIGINT       PRIMARY KEY,
    requirements_id BIGINT       NOT NULL REFERENCES requirements(id),
    name            VARCHAR(100) NOT NULL,
    credits         INTEGER      NOT NULL
);
