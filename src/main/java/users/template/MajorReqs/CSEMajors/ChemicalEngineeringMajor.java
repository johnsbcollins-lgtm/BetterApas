package users.template.MajorReqs.CSEMajors;

/*
    Chemical Engineering B.Ch.E. (College of Science and Engineering)
    Chemical engineers design the processes that turn raw materials into products like fuels, medicines,
    plastics and food, using chemistry, physics, math and biology.
    Source: UMN Twin Cities Catalog, Chemical Engineering B.Ch.E. requirements
    https://umtc.catalog.prod.coursedog.com/programs/016021407/requirements-5zPfg
    CSE 1001 comes from CSEMajor.
    Where the catalog allows a choice, the CSE/engineering version is listed and the alternatives noted here:
        MATH 1371/1372/2374/2373 or MATH 1271/1272/2263/2243 (or the honors versions)
        CHEM 1071/1072 or CHEM 1061/1062 (or the honors or life-sciences versions)
        PHYS 1301W/1302W or PHYS 1401V/1402V or PHYS 1221/1222
        CSCI 1133 or CSCI 1113 or CSCI 1103
    The math, chemistry, physics and CHEN 2001 courses are needed to be admitted to the major.
 */
public class ChemicalEngineeringMajor extends CSEMajor {
    public ChemicalEngineeringMajor() {
        super();
        majorCourses = new String[]{
                //Admission requirements
                "MATH 1371 – CSE Calculus I: 4",
                "MATH 1372 – CSE Calculus II: 4",
                "MATH 2374 – CSE Multivariable Calculus and Vector Analysis: 4",
                "CHEM 1071 – General Chemistry I for Physical Scientists and Engineers: 3",
                "CHEM 1065 – Chemical Principles I Laboratory: 1",
                "CHEM 1072 – General Chemistry II for Physical Scientists and Engineers: 3",
                "CHEM 1066 – Chemical Principles II Laboratory: 1",
                "PHYS 1301W – Introductory Physics for Science and Engineering I: 4",
                "PHYS 1302W – Introductory Physics for Science and Engineering II: 4",
                "CHEN 2001 – Material and Energy Balances: 4",
                //Math, programming and chemistry
                "MATH 2373 – CSE Linear Algebra and Differential Equations: 4",
                "CSCI 1133 – Introduction to Computing and Programming Concepts: 4",
                "CHEM 2301 – Organic Chemistry I: 3",
                "CHEM 2302 – Organic Chemistry II: 3",
                "CHEM 2311 – Organic Lab: 4",
                "CHEM 4501 – Introduction to Thermodynamics, Kinetics, and Statistical Mechanics: 3",
                //Chemical Engineering core (11 courses, 38 credits)
                "CHEN 3005 – Transport Phenomena: Momentum and Heat: 4",
                "CHEN 3006 – Mass Transport and Separation Processes: 4",
                "CHEN 3101 – Chemical Engineering Thermodynamics: 4",
                "CHEN 3102 – Reaction Kinetics and Reactor Engineering: 4",
                "CHEN 3201 – Numerical Methods in ChEn Applications: 3",
                "CHEN 3401W – Junior Chemical Engineering Lab: 3",
                "CHEN 3701 – Introduction to Biomolecular Engineering: 3",
                "CHEN 4401W – Senior Chemical Engineering Lab: 3",
                "CHEN 4501W – Chemical Engineering Design: 4",
                "CHEN 4601 – Process Control: 3",
                "MATS 3011 – Introduction to Materials Science and Engineering: 3"};
        //Chemistry elective (3: CHEM 3101, CHEM 4502 or Polymers) + technical electives (8 credits, 3 courses)
        courseElecCredits = 11;
    }
}
