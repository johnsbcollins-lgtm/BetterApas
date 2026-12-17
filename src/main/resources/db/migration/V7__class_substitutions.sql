-- V7: class substitutions. A required course can be replaced by other courses the catalog accepts instead,
-- e.g. MATH 1371 by MATH 1271, or CSCI 2011 by MATH 3283W + MATH 4707. Once the user checks off every
-- course of one option, the required course counts as done.
-- Sources: the "or" choices in each major's catalog requirements, listed in docs/catalog-sources.md.
-- Titles and credits: UMN Twin Cities catalog (umtc.catalog.prod.coursedog.com), checked December 2026.

-- Like prereq_link: a course's options are numbered; an option is met once ALL its courses are completed,
-- and the course is replaced by ANY one option.
CREATE TABLE course_substitution (
    id               BIGINT      PRIMARY KEY,
    course_code      VARCHAR(20) NOT NULL REFERENCES course(code),
    option_group     INTEGER     NOT NULL,
    replacement_code VARCHAR(20) NOT NULL REFERENCES course(code),
    CONSTRAINT replacement_once_per_option UNIQUE (course_code, option_group, replacement_code)
);

-- Replacement courses that weren't in the catalog yet. They're in no requirement group, so they only show
-- in the Class Substitutes box. Their prerequisites aren't entered: the text says to see the catalog, so the
-- app never treats them as "no prerequisites" (that would wrongly meet same-semester links like
-- "MATH 1271 (can be concurrent)").
INSERT INTO course (code, title, credits, prereq_text) VALUES
    ('AEM 2011', 'Statics', 3, 'See the UMN catalog'),
    ('AEM 2012', 'Dynamics', 3, 'See the UMN catalog'),
    ('APEC 3003', 'Introduction to Applied Econometrics', 4, 'See the UMN catalog'),
    ('APEC 4821W', 'Business Economics and Strategy', 3, 'See the UMN catalog'),
    ('CFAN 3201', 'Career and Internship Preparation', 1, 'See the UMN catalog'),
    ('CHEM 1061', 'Chemical Principles I', 3, 'See the UMN catalog'),
    ('CHEM 1062', 'Chemical Principles II', 3, 'See the UMN catalog'),
    ('CHEM 1071H', 'Honors Chemistry I', 3, 'See the UMN catalog'),
    ('CHEM 1072H', 'Honors Chemistry II', 3, 'See the UMN catalog'),
    ('COMM 1101', 'Introduction to Public Speaking', 3, 'See the UMN catalog'),
    ('COMM 3422', 'Interviewing and Communication', 3, 'See the UMN catalog'),
    ('COMM 3441', 'Introduction to Organizational Communication', 3, 'See the UMN catalog'),
    ('CSCI 1103', 'Introduction to Computer Programming in Java', 4, 'See the UMN catalog'),
    ('CSCI 1113', 'Introduction to C/C++ Programming for Scientists and Engineers', 4, 'See the UMN catalog'),
    ('CSCI 1913', 'Introduction to Algorithms, Data Structures, and Program Development', 4, 'See the UMN catalog'),
    ('CSCI 3921W', 'Social, Legal, and Ethical Issues in Computing', 3, 'See the UMN catalog'),
    ('ECON 1101', 'Principles of Microeconomics', 4, 'See the UMN catalog'),
    ('ECON 1102', 'Principles of Macroeconomics', 4, 'See the UMN catalog'),
    ('EE 1301', 'Introduction to Computing Systems', 4, 'See the UMN catalog'),
    ('INET 3011W', 'Social Impact of Information Technology', 3, 'See the UMN catalog'),
    ('MATH 1271', 'Calculus I', 4, 'See the UMN catalog'),
    ('MATH 1272', 'Calculus II', 4, 'See the UMN catalog'),
    ('MATH 1571H', 'Honors Calculus I', 4, 'See the UMN catalog'),
    ('MATH 1572H', 'Honors Calculus II', 4, 'See the UMN catalog'),
    ('MATH 2142', 'Elementary Linear Algebra', 4, 'See the UMN catalog'),
    ('MATH 2243', 'Linear Algebra and Differential Equations', 4, 'See the UMN catalog'),
    ('MATH 2263', 'Multivariable Calculus', 4, 'See the UMN catalog'),
    ('MATH 4707', 'Introduction to Combinatorics and Graph Theory', 4, 'See the UMN catalog'),
    ('PHYS 1221', 'Introductory Physics for Life Science Majors I', 4, 'See the UMN catalog'),
    ('PHYS 1222', 'Introductory Physics for Life Science Majors II', 4, 'See the UMN catalog'),
    ('PHYS 1401V', 'Honors Physics I', 4, 'See the UMN catalog'),
    ('PHYS 1402V', 'Honors Physics II', 4, 'See the UMN catalog'),
    ('STAT 3022', 'Data Analysis', 4, 'See the UMN catalog');

INSERT INTO course_substitution (id, course_code, option_group, replacement_code) VALUES
    -- CSE math and physics (Mechanical, Chemical, Mathematics, Computer Science)
    (1, 'MATH 1371', 1, 'MATH 1271'),
    (2, 'MATH 1371', 2, 'MATH 1571H'),
    (3, 'MATH 1372', 1, 'MATH 1272'),
    (4, 'MATH 1372', 2, 'MATH 1572H'),
    (5, 'MATH 2373', 1, 'MATH 2243'),
    (6, 'MATH 2374', 1, 'MATH 2263'),
    (7, 'PHYS 1301W', 1, 'PHYS 1401V'),
    (8, 'PHYS 1301W', 2, 'PHYS 1221'),
    (9, 'PHYS 1302W', 1, 'PHYS 1402V'),
    (10, 'PHYS 1302W', 2, 'PHYS 1222'),
    (11, 'CHEM 1071', 1, 'CHEM 1061'),
    (12, 'CHEM 1071', 2, 'CHEM 1071H'),
    (13, 'CHEM 1072', 1, 'CHEM 1062'),
    (14, 'CHEM 1072', 2, 'CHEM 1072H'),
    (15, 'CSCI 1133', 1, 'CSCI 1113'),
    (16, 'CSCI 1133', 2, 'CSCI 1103'),
    -- Mechanical Engineering
    (17, 'AEM 2021', 1, 'AEM 2011'),
    (18, 'AEM 2021', 1, 'AEM 2012'),
    (19, 'ME 2021', 1, 'EE 1301'),
    (20, 'ME 2021', 2, 'CSCI 1113'),
    -- Computer Science
    (21, 'CSCI 1933', 1, 'CSCI 1913'),
    (22, 'CSCI 2011', 1, 'MATH 3283W'),
    (23, 'CSCI 2011', 1, 'MATH 4707'),
    (24, 'CSCI 2033', 1, 'MATH 2142'),
    (25, 'CSCI 2033', 2, 'MATH 2243'),
    (26, 'CSCI 2033', 2, 'MATH 4242'),
    (27, 'CSCI 3923', 1, 'CSCI 3921W'),
    (28, 'CSCI 3923', 2, 'INET 3011W'),
    (29, 'STAT 3021', 1, 'STAT 3011'),
    (30, 'STAT 3021', 1, 'STAT 3022'),
    -- Carlson
    (31, 'ECON 1165', 1, 'ECON 1101'),
    -- Applied Economics
    (32, 'MATH 1142', 1, 'MATH 1271'),
    (33, 'STAT 3011', 1, 'BA 2551'),
    (34, 'APEC 1101', 1, 'ECON 1101'),
    (35, 'APEC 1102', 1, 'ECON 1102'),
    (36, 'APEC 1001', 1, 'CFAN 3201'),
    (37, 'APEC 3002', 1, 'APEC 3003'),
    (38, 'APEC 4221W', 1, 'APEC 4821W'),
    (39, 'AECM 2421W', 1, 'COMM 1101'),
    (40, 'AECM 3431', 1, 'COMM 3422'),
    (41, 'AECM 3431', 2, 'COMM 3441');
