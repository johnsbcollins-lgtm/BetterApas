package users.template.MajorReqs.CSEMajors;

import users.template.MajorReqs.Major;

/*
    College of Science and Engineering: classes every CSE student must take, whatever their major.
    Specific CSE majors (e.g. Computer Science) should extend this class and set majorCourses and
    courseElecCredits in their constructor, the same way FinanceMajor extends CarlsonMajor.

    Source: UMN Twin Cities catalog (Fall 2026), Computer Science B.S. program requirements:
    "All freshmen in the College of Science and Engineering must complete CSE 1001: First-Year Experience."
    Math/physics/chemistry requirements are NOT college-wide in CSE: they differ by major, so they belong
    in each major's class, not here.
 */
public class CSEMajor implements Major {
    protected String[][] reqCourses = {
        //1st array: CSE Required Classes (required of all CSE freshmen)
        {"CSE 1001 – First-Year Experience: 1"}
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
        return "CSE";
    }
    public String getCollegeFullName() {
        return "College of Science and Engineering";
    }
    public String[] getCategoryNames() {
        return new String[]{"CSE Required Classes"};
    }
}
