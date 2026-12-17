-- V6: Computer Science B.S.Comp.Sc. (College of Science and Engineering).
-- Source: UMN Twin Cities Catalog, checked December 2026 (see docs/catalog-sources.md).
-- Where the catalog allows a choice, the preferred option is listed and the others are in the docs.
-- Elective credits (23): technical electives plus one upper-division math-oriented course, 23 credits minimum.

INSERT INTO major (name, college_code, elective_credits) VALUES
    ('Computer Science', 'CSE', 23);

-- CSCI 1133 was already in the catalog with no prerequisite text; the catalog says "none".
INSERT INTO course (code, title, credits, prereq_text) VALUES
    ('CSCI 1933', 'Introduction to Algorithms and Data Structures', 4,
        'CSCI 1133; MATH 1371 (or 1271 or 1571H) (can be concurrent)'),
    ('CSCI 2011', 'Discrete Structures of Computer Science', 4, 'MATH 1371 (or 1271 or 1571H)'),
    ('CSCI 2021', 'Machine Architecture and Organization', 4, 'CSCI 1933 (or 1913 or 1933H)'),
    ('CSCI 2033', 'Elementary Computational Linear Algebra', 4,
        'CSCI 1133 (or 1103 or 1113); MATH 1371 (or 1271 or 1571H)'),
    ('CSCI 2041', 'Advanced Programming Principles', 4, 'CSCI 1933 (or 1913 or 1933H); CSCI 2011 (or 2011H)'),
    ('CSCI 3081W', 'Program Design and Development', 4,
        'CSCI 2021, CSCI 2041; CSci upper division (or CSci grad or department consent)'),
    ('CSCI 3923', 'Ethics in Computing', 1, ''),
    ('CSCI 4041', 'Algorithms and Data Structures', 4, 'CSCI 1933 (or 1913 or 1933H) and CSCI 2011; or graduate standing'),
    ('CSCI 4061', 'Introduction to Operating Systems', 4,
        'CSCI 2021 or EE 2361; CS, CompE, EE or ITI upper division, or department permission'),
    ('STAT 3021', 'Introduction to Probability and Statistics', 3, 'MATH 1372 (or 1272, 1472 or 1572H)');

INSERT INTO requirement_group (id, name, college_code, major_name, position) VALUES
    (14, 'Computer Science Specific Courses', NULL, 'Computer Science', 0);

INSERT INTO group_course (group_id, course_code, position) VALUES
    (14, 'MATH 1371', 0),
    (14, 'MATH 1372', 1),
    (14, 'CSCI 1133', 2),
    (14, 'CSCI 1933', 3),
    (14, 'CSCI 2011', 4),
    (14, 'PHYS 1301W', 5),
    (14, 'PHYS 1302W', 6),
    (14, 'CSCI 2021', 7),
    (14, 'CSCI 2033', 8),
    (14, 'CSCI 2041', 9),
    (14, 'CSCI 3081W', 10),
    (14, 'CSCI 4041', 11),
    (14, 'CSCI 4061', 12),
    (14, 'CSCI 3923', 13),
    (14, 'STAT 3021', 14);

INSERT INTO prereq_link (id, course_code, option_group, required_code, concurrent_ok) VALUES
    (195, 'CSCI 1933', 0, 'CSCI 1133', FALSE),
    (196, 'CSCI 1933', 1, 'MATH 1371', TRUE),
    (197, 'CSCI 1933', 1, 'MATH 1271', TRUE),
    (198, 'CSCI 1933', 1, 'MATH 1571H', TRUE),
    (199, 'CSCI 2011', 0, 'MATH 1371', FALSE),
    (200, 'CSCI 2011', 0, 'MATH 1271', FALSE),
    (201, 'CSCI 2011', 0, 'MATH 1571H', FALSE),
    (202, 'CSCI 2021', 0, 'CSCI 1933', FALSE),
    (203, 'CSCI 2021', 0, 'CSCI 1913', FALSE),
    (204, 'CSCI 2021', 0, 'CSCI 1933H', FALSE),
    (205, 'CSCI 2033', 0, 'CSCI 1133', FALSE),
    (206, 'CSCI 2033', 0, 'CSCI 1103', FALSE),
    (207, 'CSCI 2033', 0, 'CSCI 1113', FALSE),
    (208, 'CSCI 2033', 1, 'MATH 1371', FALSE),
    (209, 'CSCI 2033', 1, 'MATH 1271', FALSE),
    (210, 'CSCI 2033', 1, 'MATH 1571H', FALSE),
    (211, 'CSCI 2041', 0, 'CSCI 1933', FALSE),
    (212, 'CSCI 2041', 0, 'CSCI 1913', FALSE),
    (213, 'CSCI 2041', 0, 'CSCI 1933H', FALSE),
    (214, 'CSCI 2041', 1, 'CSCI 2011', FALSE),
    (215, 'CSCI 2041', 1, 'CSCI 2011H', FALSE),
    (216, 'CSCI 3081W', 0, 'CSCI 2021', FALSE),
    (217, 'CSCI 3081W', 1, 'CSCI 2041', FALSE),
    (218, 'CSCI 4041', 0, 'CSCI 1933', FALSE),
    (219, 'CSCI 4041', 0, 'CSCI 1913', FALSE),
    (220, 'CSCI 4041', 0, 'CSCI 1933H', FALSE),
    (221, 'CSCI 4041', 1, 'CSCI 2011', FALSE),
    (222, 'CSCI 4041', 1, 'CSCI 2011H', FALSE),
    (223, 'CSCI 4061', 0, 'CSCI 2021', FALSE),
    (224, 'CSCI 4061', 0, 'EE 2361', FALSE),
    (225, 'STAT 3021', 0, 'MATH 1372', FALSE),
    (226, 'STAT 3021', 0, 'MATH 1272', FALSE),
    (227, 'STAT 3021', 0, 'MATH 1472', FALSE),
    (228, 'STAT 3021', 0, 'MATH 1572H', FALSE);
