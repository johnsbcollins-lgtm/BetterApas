# Course catalog sources and notes

The course lists, credits and prerequisites live in the database, loaded by
`src/main/resources/db/migration/V2__course_catalog.sql`. These notes were kept from the old Java
classes that used to hold the lists: where each list came from, which alternative courses the catalog
accepts, and requirements the app doesn't track as checkboxes.

To update the catalog, add a new migration (`V3__...sql`) rather than editing V2.

## Carlson (college-wide)

Carlson School of Management: the prerequisites, Maroon and Gold Impact Core, and required courses every
Carlson (B.S.B.) student takes, whatever their major.
Source: the "Required Prerequisites", "Required Courses" and "Impact Core" sections of any Carlson major, e.g.
https://umtc.catalog.prod.coursedog.com/programs/000420502/requirements-5zPfg
Impact Core courses with no prerequisites of their own still need the Impact Core entry courses
(ECON 1165 or 1101, ACCT 2051, BA 2551, BA 2051), so those are their prerequisite links.

## Finance

Finance B.S.B. (Carlson School of Management)
Source: UMN Twin Cities Catalog, Finance B.S.B. requirements
https://umtc.catalog.prod.coursedog.com/programs/102220502/requirements-5zPfg

## Accounting

Accounting B.S.B. (Carlson School of Management)
Source: UMN Twin Cities Catalog, Accounting B.S.B. requirements
https://umtc.catalog.prod.coursedog.com/programs/000420502/requirements-5zPfg
The Carlson prerequisites, Impact Core and required courses come from the Carlson college-wide list.
Not tracked as checkboxes:
- International Experience (study abroad or a short-term program) is required.
- One upper-division writing intensive course in the major (ACCT 5121W, below, counts).
- CPA certification needs 150 credit hours, which can be finished after the degree.

## CSE (college-wide)

College of Science and Engineering: classes every CSE student must take, whatever their major.

Source: UMN Twin Cities catalog (Fall 2026), Computer Science B.S. program requirements:
"All freshmen in the College of Science and Engineering must complete CSE 1001: First-Year Experience."
Math/physics/chemistry requirements are NOT college-wide in CSE: they differ by major, so they're listed under
each major.

## Mechanical Engineering

Mechanical Engineering B.M.E. (College of Science and Engineering)
Source: UMN Twin Cities Catalog, Mechanical Engineering B.M.E. requirements
https://umtc.catalog.prod.coursedog.com/programs/052822207/requirements-5zPfg
CSE 1001 comes from the CSE college-wide list.
Where the catalog allows a choice, the CSE version is listed and the alternatives are noted here:
MATH 1371/1372/2374/2373 or MATH 1271/1272/2263/2243 (or the honors 157x versions)
PHYS 1301W/1302W or PHYS 1401V/1402V or PHYS 1221/1222
CHEM 1071 or CHEM 1071H, 1061 or 1081
AEM 2021 or AEM 2011 + AEM 2012
ME 2021 or EE 1301 or CSCI 1113
The first 9 courses (math, physics, chemistry, statics) plus MATS 2001 or ME 3331 are needed to be admitted
to the major.

## Chemical Engineering

Chemical Engineering B.Ch.E. (College of Science and Engineering)
Chemical engineers design the processes that turn raw materials into products like fuels, medicines,
plastics and food, using chemistry, physics, math and biology.
Source: UMN Twin Cities Catalog, Chemical Engineering B.Ch.E. requirements
https://umtc.catalog.prod.coursedog.com/programs/016021407/requirements-5zPfg
CSE 1001 comes from the CSE college-wide list.
Where the catalog allows a choice, the CSE/engineering version is listed and the alternatives noted here:
MATH 1371/1372/2374/2373 or MATH 1271/1272/2263/2243 (or the honors versions)
CHEM 1071/1072 or CHEM 1061/1062 (or the honors or life-sciences versions)
PHYS 1301W/1302W or PHYS 1401V/1402V or PHYS 1221/1222
CSCI 1133 or CSCI 1113 or CSCI 1103
The math, chemistry, physics and CHEN 2001 courses are needed to be admitted to the major.

## CLA (college-wide)

College of Liberal Arts: classes every CLA student must take, whatever their major.

Source: UMN Twin Cities catalog (Fall 2026), CLA "Collegiate Requirements" (e.g. History B.A.), and the
UMN sample plans for course titles/credits:
- All incoming CLA freshmen complete the First-Year Experience sequence: CLA 1001 and CLA 1002, 1 credit each.
- All incoming CLA freshmen (BA, BS, or BIS) complete CLA 3002 or another approved career or internship
course (CLA 3101, 3201, 3301, 3896, or 3996).

Other CLA collegiate requirements are not specific classes, so they aren't listed here yet:
- BA degrees: 4 semesters of a second language (C- or better, or S), or proficiency.
- BA degrees: 18 upper-division credits outside the major designator.
- A capstone in at least one CLA major (comes from the major).

## CFANS (college-wide)

College of Food, Agricultural and Natural Resource Sciences: requirements every CFANS student must meet,
whatever their major. 
Source: UMN Twin Cities catalog, CFANS "Collegiate Requirements" (e.g. Applied Economics B.S.):
- Experiential Learning (EL): learning by doing, e.g. an internship, off-campus study, field research or
service-learning. CFAN 3096 (internship reflection) is one common way to meet it.
- Interdisciplinary Learning (ID): a course that covers at least two academic disciplines.
Each major lists which of its courses count for EL and ID, so the course here is one example of each,
the same way the CLA list has CLA 3002 "or another approved course".

## Applied Economics

Applied Economics B.S. (College of Food, Agricultural and Natural Resource Sciences)
Applied economics uses economic tools to study real-world decisions about food, agriculture, natural
resources, business, trade and public policy.
Source: UMN Twin Cities Catalog, Applied Economics B.S. requirements
https://umtc.catalog.prod.coursedog.com/programs/008320130/requirements-5zPfg
and the sample plan https://sampleplan.umn.edu/twin-cities/applied-economics-bs
The CFANS Experiential and Interdisciplinary Learning requirements come from the CFANS college-wide list.
Where the catalog allows a choice, the sample plan's course is listed and the alternatives noted here:
MATH 1142 or MATH 1271;  STAT 3011 or BA 2551;  APEC 1101 or ECON 1101;  APEC 1102 or ECON 1102
APEC 1001 or CFAN 3201;  APEC 3002 or APEC 3003;  APEC 4221W or APEC 4821W
Communication core (10 credits): AECM 2421W or COMM 1101; WRIT 3562W; AECM 3431 or COMM 3422/3441,
WRIT 3029W or WRIT 3441
Not tracked as checkboxes: one upper-division writing intensive course in the major (APEC 4221W counts),
and at least 14 upper-division major credits taken on the Twin Cities campus.

## Mathematics

Mathematics B.S.Math. (College of Science and Engineering), no sub-plan
Source: UMN Twin Cities Catalog, Mathematics B.S.Math. requirements
https://umtc.catalog.prod.coursedog.com/programs/052027207/requirements-5zPfg
CSE 1001 comes from the CSE college-wide list.
Admission to the major: Calculus I and II, one of linear algebra or multivariable calculus, and Physics I and II.
Where the catalog allows a choice, one option is listed and the alternatives noted here:
MATH 1371/1372 or MATH 1271/1272 or MATH 1571H/1572H (or the UMTYMP versions)
MATH 2373 or MATH 2243, 2142, 2574H; MATH 2374 or MATH 2263, 2573H
Honors students may take MATH 3592H and 3593H in place of linear algebra, multivariable calculus and MATH 3283W
PHYS 1301W/1302W or PHYS 1401V/1402V or PHYS 1221/1222
CSCI 1133 (preferred) or CSCI 1103, 1113, 1133H
Algebra (two courses, at least one theoretical): MATH 4281 listed; theoretical options also include
  MATH 5248, 5251, 5285H, 5286H, 5385. MATH 4242 is listed as the second ("further discrete or algebraic")
  course; other options are MATH 5165, 5335, 5345H, 5485, 5705, 5707, 5711.
Analysis (two courses): MATH 4603 and 4604 listed; many other options (e.g. MATH 4567, 5525, 5583, 5651).
Not tracked as checkboxes (counted in the 22 elective credits):
  four upper-division MATH electives (14-16 credits; MATH 4xxx/5xxx, STAT 5101/5102 and others)
  technical electives: at least 6 credits, 3xxx or higher with a calculus prerequisite, from one discipline
  (chemistry, chemical engineering/materials science, computer science, physics, economics, statistics or math)
Upper-division writing intensive in the major: MATH 3283W meets it.
MATH 3283W, 4067W, 49xx and 5900 don't count as upper-division math or technical electives.
At least 20 upper-division major credits must be taken on the Twin Cities campus.
Minimum 66 major credits (30 foundational + 36 upper-division).

## Computer Science

Computer Science B.S.Comp.Sc. (College of Science and Engineering)
Source: UMN Twin Cities Catalog, Computer Science B.S.Comp.Sc. requirements
https://umtc.catalog.prod.coursedog.com/programs/019627107/requirements-5zPfg
CSE 1001 comes from the CSE college-wide list.
Admission to the major is competitive (technical GPA; 3.2+ is guaranteed admission). Before applying, students
need Calculus I and II, discrete structures and the CS introductory core with C- or better.
Where the catalog allows a choice, the preferred option is listed and the alternatives noted here:
MATH 1371/1372 or MATH 1271/1272 or MATH 1571H/1572H (or the UMTYMP versions)
CSCI 2011 or 2011H; or MATH 3283W + MATH 4707 (waives 4 technical elective credits and meets the
  upper-division math-oriented requirement)
CS introductory core: CSCI 1133 + 1933 (preferred, or the honors versions); or CSCI 1103/1113 + 1913;
  or CSCI 1103/1113 + 1933 + 1923
Second science: PHYS 1302W listed; alternatives are PHYS 1402V/1222, Chemistry I or II (CHEM 1071/1072 and
  others, with labs), or ESCI 2201, GCD 3022, PSY 3011. Physics I: PHYS 1301W or 1401V or 1221.
CSCI 2021 (EE 2361 only for EE/CompE double majors)
Linear algebra: CSCI 2033 or MATH 2142; or MATH 3592H + 3593H; or MATH 2243/2373/2574H + MATH 4242 (the
  4242 pair waives 4 technical elective credits and meets the math-oriented requirement)
Ethics: CSCI 3923 (1 cr) or CSCI 3921W or INET 3011W
Statistics: STAT 3021 (preferred); other options for some double majors (IE 3521, EE 3025, STAT 4101 and
  others), or STAT 3011 + STAT 3022
Not tracked as checkboxes (counted in the 23 elective credits):
  technical electives plus one upper-division math-oriented course, 23 credits minimum, 11 of them CSCI
Upper-division writing intensive in the major: CSCI 3081W meets it.
At least 19 upper-division major credits must be taken on the Twin Cities campus.

## Class substitutions

`V7__class_substitutions.sql` turns the "or" choices above into the Class Substitutes box on the courses page:
a required course, and under it each set of courses that can replace it. Checking every course in one set
checks off the required course (its credits are replaced by the replacement courses' credits).
Only choices that apply to every major listing the course are included. Left out on purpose:
- Computer Science's chemistry/other-science option for PHYS 1302W (it doesn't count for the engineering majors).
- MATH 3592H + 3593H for Mathematics honors students (one pair replacing three courses).
- CSCI 1103/1113 + 1933 + 1923 for the CS intro core, and the double-major statistics options.
Replacement courses not otherwise in the catalog have "See the UMN catalog" as their prerequisite text, so
the app never treats them as having no prerequisites.
