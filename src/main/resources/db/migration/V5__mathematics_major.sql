-- V5: Mathematics B.S.Math. (College of Science and Engineering), no sub-plan.
-- Source: UMN Twin Cities Catalog, checked December 2026 (see docs/catalog-sources.md).
-- Where the catalog allows a choice, one common option is listed and the others are in the docs.
-- Elective credits (22): four upper-division MATH electives (14-16 credits) plus 6 credits of technical electives.

INSERT INTO major (name, college_code, elective_credits) VALUES
    ('Mathematics', 'CSE', 22);

INSERT INTO course (code, title, credits, prereq_text) VALUES
    ('MATH 3283W', 'Sequences, Series, and Foundations: Writing Intensive', 4,
        'MATH 2243, 2263, 2373 or 2374 with C- or better (can be concurrent)'),
    ('MATH 4242', 'Applied Linear Algebra', 4, 'MATH 2243, 2373 or 2573'),
    ('MATH 4281', 'Introduction to Modern Algebra', 4, 'MATH 2283 or 3283W, or instructor consent'),
    ('MATH 4603', 'Advanced Calculus I', 4,
        'MATH 2243 or 2373, and MATH 2263 or 2374; or MATH 2574; or instructor consent'),
    ('MATH 4604', 'Advanced Calculus II', 4, 'MATH 4603 or 5615, or instructor consent');

INSERT INTO requirement_group (id, name, college_code, major_name, position) VALUES
    (13, 'Mathematics Specific Courses', NULL, 'Mathematics', 0);

INSERT INTO group_course (group_id, course_code, position) VALUES
    (13, 'MATH 1371', 0),
    (13, 'MATH 1372', 1),
    (13, 'MATH 2373', 2),
    (13, 'MATH 2374', 3),
    (13, 'PHYS 1301W', 4),
    (13, 'PHYS 1302W', 5),
    (13, 'CSCI 1133', 6),
    (13, 'MATH 3283W', 7),
    (13, 'MATH 4281', 8),
    (13, 'MATH 4242', 9),
    (13, 'MATH 4603', 10),
    (13, 'MATH 4604', 11);

-- MATH 4603's "or MATH 2574" alternative can't be expressed as links (it replaces both groups);
-- honors students can use the manual box.
INSERT INTO prereq_link (id, course_code, option_group, required_code, concurrent_ok) VALUES
    (180, 'MATH 3283W', 0, 'MATH 2243', TRUE),
    (181, 'MATH 3283W', 0, 'MATH 2263', TRUE),
    (182, 'MATH 3283W', 0, 'MATH 2373', TRUE),
    (183, 'MATH 3283W', 0, 'MATH 2374', TRUE),
    (184, 'MATH 4242', 0, 'MATH 2243', FALSE),
    (185, 'MATH 4242', 0, 'MATH 2373', FALSE),
    (186, 'MATH 4242', 0, 'MATH 2573', FALSE),
    (187, 'MATH 4281', 0, 'MATH 3283W', FALSE),
    (188, 'MATH 4281', 0, 'MATH 2283', FALSE),
    (189, 'MATH 4603', 0, 'MATH 2243', FALSE),
    (190, 'MATH 4603', 0, 'MATH 2373', FALSE),
    (191, 'MATH 4603', 1, 'MATH 2263', FALSE),
    (192, 'MATH 4603', 1, 'MATH 2374', FALSE),
    (193, 'MATH 4604', 0, 'MATH 4603', FALSE),
    (194, 'MATH 4604', 0, 'MATH 5615', FALSE);
