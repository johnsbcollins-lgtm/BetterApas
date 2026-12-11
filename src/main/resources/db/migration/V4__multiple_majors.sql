-- V4: a user can have several majors, all in the same college (the app checks the college; SQL can't easily).
-- position keeps them in the order the user picked them.
-- No UNIQUE (requirements_id, major_name): when the list is reordered Hibernate rewrites rows one at a time,
-- which would briefly hold the same major twice. The app rejects duplicates instead.
CREATE TABLE requirements_major (
    requirements_id BIGINT       NOT NULL REFERENCES requirements(id),
    position        INTEGER      NOT NULL,
    major_name      VARCHAR(100) NOT NULL REFERENCES major(name),
    PRIMARY KEY (requirements_id, position)
);

-- everyone's existing single major becomes their first (and only) major
INSERT INTO requirements_major (requirements_id, position, major_name)
SELECT id, 0, major_name FROM requirements;

ALTER TABLE requirements DROP COLUMN major_name;
