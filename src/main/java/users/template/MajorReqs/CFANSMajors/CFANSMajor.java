package users.template.MajorReqs.CFANSMajors;

import users.template.MajorReqs.Major;

/*
    College of Food, Agricultural and Natural Resource Sciences: requirements every CFANS student must meet,
    whatever their major. Specific CFANS majors extend this class and set majorCourses and courseElecCredits
    in their constructor, the same way FinanceMajor extends CarlsonMajor.

    Source: UMN Twin Cities catalog, CFANS "Collegiate Requirements" (e.g. Applied Economics B.S.):
    - Experiential Learning (EL): learning by doing, e.g. an internship, off-campus study, field research or
      service-learning. CFAN 3096 (internship reflection) is one common way to meet it.
    - Interdisciplinary Learning (ID): a course that covers at least two academic disciplines.
    Each major lists which of its courses count for EL and ID, so the course here is one example of each,
    the same way CLAMajor lists CLA 3002 "or another approved course".
 */
public class CFANSMajor implements Major {
    protected String[][] reqCourses = {
        //1st array: CFANS Required Classes
        {"CFAN 3096 – Making the Most of your Professional Experience (or another Experiential Learning course): 1",
         "APEC 3202 – An Introduction to the Food System (or another Interdisciplinary Learning course): 3"}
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
        return "CFANS";
    }
    public String getCollegeFullName() {
        return "College of Food, Agricultural and Natural Resource Sciences";
    }
    public String[] getCategoryNames() {
        return new String[]{"CFANS Required Classes"};
    }
}
