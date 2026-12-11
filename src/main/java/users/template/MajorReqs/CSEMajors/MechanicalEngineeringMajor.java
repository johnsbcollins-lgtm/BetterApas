package users.template.MajorReqs.CSEMajors;

/*
    Mechanical Engineering B.M.E. (College of Science and Engineering)
    Source: UMN Twin Cities Catalog, Mechanical Engineering B.M.E. requirements
    https://umtc.catalog.prod.coursedog.com/programs/052822207/requirements-5zPfg
    CSE 1001 comes from CSEMajor.
    Where the catalog allows a choice, the CSE version is listed and the alternatives are noted here:
        MATH 1371/1372/2374/2373 or MATH 1271/1272/2263/2243 (or the honors 157x versions)
        PHYS 1301W/1302W or PHYS 1401V/1402V or PHYS 1221/1222
        CHEM 1071 or CHEM 1071H, 1061 or 1081
        AEM 2021 or AEM 2011 + AEM 2012
        ME 2021 or EE 1301 or CSCI 1113
    The first 9 courses (math, physics, chemistry, statics) plus MATS 2001 or ME 3331 are needed to be admitted
    to the major.
 */
public class MechanicalEngineeringMajor extends CSEMajor {
    public MechanicalEngineeringMajor() {
        super();
        majorCourses = new String[]{
                //Admission requirements
                "MATH 1371 – CSE Calculus I: 4",
                "MATH 1372 – CSE Calculus II: 4",
                "MATH 2374 – CSE Multivariable Calculus and Vector Analysis: 4",
                "PHYS 1301W – Introductory Physics for Science and Engineering I: 4",
                "PHYS 1302W – Introductory Physics for Science and Engineering II: 4",
                "CHEM 1071 – General Chemistry I for Physical Scientists and Engineers: 3",
                "CHEM 1065 – Chemical Principles I Laboratory: 1",
                "AEM 2021 – Statics and Dynamics: 4",
                //Linear algebra & differential equations
                "MATH 2373 – CSE Linear Algebra and Differential Equations: 4",
                //Major core
                "MATS 2001 – Introduction to the Science of Engineering Materials: 3",
                "MATS 2002 – Introduction to the Science of Engineering Materials Laboratory: 1",
                "ME 3331 – Thermodynamics: 3",
                "ME 2021 – Introduction to Programming and Computations for Mechanical Engineers: 4",
                "ME 2011 – Introduction to Engineering: 4",
                "AEM 3031 – Deformable Body Mechanics: 3",
                "EE 3005 – Fundamentals of Electrical Engineering: 4",
                "EE 3006 – Fundamentals of Electrical Engineering Laboratory: 1",
                "IE 3521 – Statistics, Quality, and Reliability: 4",
                "ME 3221 – Fundamentals of Design & Manufacturing: 4",
                "ME 3222 – Mechanisms & Machine Design: 4",
                "ME 3281 – System Dynamics and Control: 4",
                "ME 3332 – Fluid Mechanics: 3",
                "ME 3333 – Heat Transfer: 3",
                "ME 4031W – Basic Mechanical Measurements Laboratory: 4",
                "ME 4053 – Mechanical Engineering Modeling: 4",
                "ME 4054W – Design Projects: 4"};
        //Senior laboratory elective (4) + technical electives (8) + specialization elective (3-4, counted as 4)
        courseElecCredits = 16;
    }
}
