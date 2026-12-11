// How the University of Minnesota Twin Cities awards credit for AP exam scores.
// Source: UMN Office of Admissions, "Advanced Placement Course Awards" — for Fall 2026 transfer or freshman
// and Spring 2026 transfer students; the page says it is current as of December 2, 2025.
// https://admissions.tc.umn.edu/advanced-placement-course-awards
//
// Only scores that earn credit are listed. Score labels:
//   "3+" = a 3 or higher gets the full award; "4+" = a 4 or 5 gets it; separate rows when scores earn different awards.
// Exams with no credit at any score (Chinese Language and Culture, Japanese Language and Culture, Precalculus) are left out.
// Update this file when UMN publishes a new chart.
const AP_CREDIT = {
  sourceUrl: "https://admissions.tc.umn.edu/advanced-placement-course-awards",
  appliesTo: "Students starting Fall 2026 (freshman or transfer) or Spring 2026 (transfer)",
  notes: [
    "Credit is based on your first term in a degree-seeking program on the Twin Cities campus, and awards can change from year to year.",
    "Course numbers ending in 1999 are general (blanket) credit in that subject, not a specific course.",
    "Advisers may still recommend taking some intro courses at the U even with AP credit.",
  ],
  exams: [
    { exam: "Art History", awards: [{ score: "3+", credits: 4, courses: "Art History 1001 (Introduction to the History of Art)", fulfills: "Arts/Humanities core; Global Perspectives theme" }] },
    { exam: "Biology", awards: [{ score: "3+", credits: 4, courses: "Biology 1009 (General Biology)", fulfills: "Biological Sciences (with lab) core" }] },
    { exam: "Calculus AB", awards: [{ score: "3+", credits: 4, courses: "Math 1271 (Calculus I)", fulfills: "Mathematical Thinking core" }] },
    { exam: "Calculus BC", awards: [
      { score: "1–2 with AB subscore 3+", credits: 4, courses: "Math 1271 (Calculus I)", fulfills: "Mathematical Thinking core" },
      { score: "3", credits: 4, courses: "Math 1271 (Calculus I)", fulfills: "Mathematical Thinking core" },
      { score: "4+", credits: 8, courses: "Math 1271, 1272 (Calculus I–II)", fulfills: "Mathematical Thinking core" },
    ] },
    { exam: "Chemistry", awards: [
      { score: "4", credits: 4, courses: "Chemistry 1061, 1065 (Chemical Principles I with Lab)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill the Environment theme" },
      { score: "5", credits: 8, courses: "Chemistry 1061, 1062, 1065, 1066 (Chemical Principles I and II with Lab)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill the Environment theme" },
    ] },
    { exam: "Computer Science A", awards: [{ score: "3+", credits: 4, courses: "Computer Science 1103", fulfills: "" }] },
    { exam: "Computer Science Principles", awards: [{ score: "3+", credits: 4, courses: "Computer Science 1001", fulfills: "Mathematical Thinking core; Technology and Society theme" }] },
    { exam: "Cybersecurity", awards: [{ score: "4+", credits: 3, courses: "INET department credit", fulfills: "" }] },
    { exam: "Economics: Macro", awards: [{ score: "4+", credits: 4, courses: "Econ 1102 (Principles of Macroeconomics)", fulfills: "Social Sciences core; does NOT fulfill the Global Perspectives theme" }] },
    { exam: "Economics: Micro", awards: [{ score: "4+", credits: 4, courses: "Econ 1101 (Principles of Microeconomics)", fulfills: "Social Sciences core; does NOT fulfill the Global Perspectives theme" }] },
    { exam: "English Language and Composition", awards: [{ score: "4+", credits: 4, courses: "Writing 1301 (University Writing)", fulfills: "First-year writing requirement" }] },
    { exam: "English Literature and Composition", awards: [{ score: "4+", credits: 7, courses: "Writing 1301 (University Writing), 4 cr + English Literature 1999, 3 cr", fulfills: "First-year writing requirement; Literature core" }] },
    { exam: "Environmental Science", awards: [{ score: "3+", credits: 3, courses: "ESPM 1011", fulfills: "Environment theme" }] },
    { exam: "French Language and Culture", awards: [{ score: "4+", credits: 5, courses: "French 1004", fulfills: "CLA second language requirement" }] },
    { exam: "German Language and Culture", awards: [{ score: "4+", credits: 5, courses: "German 1004", fulfills: "CLA second language requirement" }] },
    { exam: "Government and Politics: American", awards: [{ score: "3+", credits: 4, courses: "Political Science 1001 (American Democracy in a Changing World)", fulfills: "Social Sciences core" }] },
    { exam: "Government and Politics: Comparative", awards: [{ score: "3+", credits: 4, courses: "Political Science 1054 (Puzzles in World Politics)", fulfills: "Social Sciences core; Global Perspectives theme" }] },
    { exam: "History: European", awards: [{ score: "3+", credits: 3, courses: "History 1031W & 1032W", fulfills: "Historical Perspectives core; Global Perspectives theme; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "History: U.S.", awards: [{ score: "3+", credits: 3, courses: "History 1301W & 1302W", fulfills: "Historical Perspectives core; does NOT fulfill the Race, Power, and Justice theme or a Writing Intensive requirement" }] },
    { exam: "History: World", awards: [{ score: "3+", credits: 3, courses: "History 1999", fulfills: "Historical Perspectives core; Global Perspectives theme; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Human Geography", awards: [{ score: "3+", credits: 4, courses: "Geography 1301 (Intro to Human Geography)", fulfills: "Social Sciences core; Global Perspectives theme; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Italian Language and Culture", awards: [{ score: "4+", credits: 5, courses: "Italian 1004", fulfills: "CLA second language requirement" }] },
    { exam: "Latin", awards: [{ score: "4+", credits: 4, courses: "Latin 3004", fulfills: "CLA second language requirement" }] },
    { exam: "Music Theory", awards: [{ score: "5", credits: 3, courses: "Music 1001 (Fundamentals of Music)", fulfills: "Arts/Humanities core" }] },
    { exam: "Physics 1", awards: [{ score: "3+", credits: 4, courses: "Physics 1101W (Fundamental Physics I)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Physics 2", awards: [{ score: "3+", credits: 4, courses: "Physics 1102W (Fundamental Physics II)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Physics C: Electricity and Magnetism", awards: [{ score: "4+", credits: 4, courses: "Physics 1302W (Introduction to Physics II)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Physics C: Mechanics", awards: [{ score: "4+", credits: 4, courses: "Physics 1301W (Introduction to Physics I)", fulfills: "Physical Sciences (with lab) core; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Psychology", awards: [{ score: "4+", credits: 4, courses: "Psychology 1001 (Introduction to Psychology)", fulfills: "Social Sciences core" }] },
    { exam: "Spanish Language and Culture", awards: [
      { score: "3", credits: 5, courses: "Spanish 1003", fulfills: "" },
      { score: "4", credits: 5, courses: "Spanish 1004", fulfills: "CLA second language requirement" },
      { score: "5", credits: 4, courses: "Spanish 3015W", fulfills: "CLA second language requirement; does NOT fulfill a Writing Intensive requirement" },
    ] },
    { exam: "Spanish Literature", awards: [{ score: "4+", credits: 7, courses: "Spanish 3015W, 4 cr + Spanish 3104W, 3 cr", fulfills: "CLA second language requirement; Literature core; does NOT fulfill a Writing Intensive requirement" }] },
    { exam: "Statistics", awards: [{ score: "4+", credits: 4, courses: "Statistics 1001 (Introduction to the Ideas of Statistics)", fulfills: "Mathematical Thinking core" }] },
    { exam: "Studio Art (2D and 3D)", awards: [{ score: "4+", credits: 3, courses: "Elective credits", fulfills: "" }] },
  ],
};
