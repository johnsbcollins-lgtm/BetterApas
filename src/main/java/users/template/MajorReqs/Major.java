package users.template.MajorReqs;

public interface Major {
    String[][] getReqCourses();
    String [] getMajorCourses();
    int getReqCategories();
    int getReqCoursesPerCategory();
    int getNumMajCourses();
    int getCourseElecCredits();
}
