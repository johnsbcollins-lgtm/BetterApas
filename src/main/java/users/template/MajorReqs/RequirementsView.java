package users.template.MajorReqs;

import java.util.List;

//What the API sends to the frontend: a plain snapshot, instead of the entity (which links to User)
public record RequirementsView(
        String majorName, String collegeName, String collegeFullName,
        //one heading per reqCourses array, e.g. "Carlson Required Classes 1"
        String[] categoryNames,
        String[][] reqCourses, int[][] coursesCompleted,
        String[] majorCourses, int[] majCoursesCompleted,
        int courseElecCredits,
        //credit breakdown: remainingCredits = totalCreditsRequired - (checked + other classes + transfer), min 0
        int totalCreditsRequired, int remainingCredits,
        int checkedCourseCredits, int otherClassCredits, int transferCredits,
        List<TakenCourseView> takenCourses,
        //Liberal Education
        List<Requirements.GenEdItem> diversifiedCore, boolean diversifiedCoreComplete,
        List<Requirements.GenEdItem> thematicCore, boolean thematicCoreComplete, int otherThemesRequired,
        List<Requirements.GenEdItem> writingRequirements, boolean writingComplete) {

    public record TakenCourseView(long id, String name, int credits) {}
}
