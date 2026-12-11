package users.template.MajorReqs;

public interface Major {
    String[][] getReqCourses();
    String [] getMajorCourses();
    int getReqCategories();
    int getReqCoursesPerCategory();
    int getNumMajCourses();
    int getCourseElecCredits();
    //Short college name used in headings and the college dropdown, e.g. "Carlson", "CSE", "CLA"
    String getCollegeName();
    //Full name, e.g. "Carlson School of Management"
    String getCollegeFullName();
    //One heading per array in getReqCourses(), in the same order
    String[] getCategoryNames();
}
