package users.template.MajorReqs.CLAMajors;

import users.template.MajorReqs.Major;

/*
    College of Liberal Arts: classes every CLA student must take, whatever their major.
    Specific CLA majors should extend this class and set majorCourses and courseElecCredits in their
    constructor, the same way FinanceMajor extends CarlsonMajor.

    Source: UMN Twin Cities catalog (Fall 2026), CLA "Collegiate Requirements" (e.g. History B.A.), and the
    UMN sample plans for course titles/credits:
    - All incoming CLA freshmen complete the First-Year Experience sequence: CLA 1001 and CLA 1002, 1 credit each.
    - All incoming CLA freshmen (BA, BS, or BIS) complete CLA 3002 or another approved career or internship
      course (CLA 3101, 3201, 3301, 3896, or 3996).

    Other CLA collegiate requirements are not specific classes, so they aren't listed here yet:
    - BA degrees: 4 semesters of a second language (C- or better, or S), or proficiency.
    - BA degrees: 18 upper-division credits outside the major designator.
    - A capstone in at least one CLA major (comes from the major).
 */
public class CLAMajor implements Major {
    protected String[][] reqCourses = {
        //1st array: CLA Required Classes
        {"CLA 1001 – First-Year Experience I: 1", "CLA 1002 – First-Year Experience II: 1",
         "CLA 3002 – Career Kickstarter (or another approved career/internship course): 1"}
    };
    protected String[] majorCourses = new String[0];
    protected int courseElecCredits = 0;

    public String[][] getReqCourses() {
        return reqCourses;
    }
    public String[] getMajorCourses() {
        return majorCourses;
    }
    public int getReqCategories() {
        return reqCourses.length;
    }
    public int getReqCoursesPerCategory() {
        int max = 0;
        for (String[] category : reqCourses) max = Math.max(max, category.length);
        return max;
    }
    public int getNumMajCourses() {
        return majorCourses.length;
    }
    public int getCourseElecCredits() {
        return courseElecCredits;
    }
    public String getCollegeName() {
        return "CLA";
    }
    public String getCollegeFullName() {
        return "College of Liberal Arts";
    }
    public String[] getCategoryNames() {
        return new String[]{"CLA Required Classes"};
    }
}
