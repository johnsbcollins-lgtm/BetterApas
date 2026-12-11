package users.template.MajorReqs;

import java.util.List;

//What the API sends to the frontend: a plain snapshot, instead of the entities (which link to User)
public record RequirementsView(
        //one or more, all in the same college, in the order picked
        List<String> majorNames, String collegeName, String collegeFullName,
        //the college's groups, then courses shared by several majors (listed once), then "<major> Specific Courses"
        List<GroupView> groups,
        int courseElecCredits,
        //credit breakdown: remainingCredits = totalCreditsRequired - (checked + other classes + transfer), min 0
        int totalCreditsRequired, int remainingCredits,
        int checkedCourseCredits, int otherClassCredits, int transferCredits,
        List<TakenCourseView> takenCourses,
        //courses (counted once each) that have prerequisites, and how many of those are done
        int prereqCoursesDone, int prereqCoursesTotal,
        //Liberal Education
        List<Requirements.GenEdItem> diversifiedCore, boolean diversifiedCoreComplete,
        List<Requirements.GenEdItem> thematicCore, boolean thematicCoreComplete, int otherThemesRequired,
        List<Requirements.GenEdItem> writingRequirements, boolean writingComplete) {

    public record GroupView(String name, boolean majorSpecific, List<CourseView> courses) {}

    public record CourseView(
            String code, String label, int credits,
            //the big box
            boolean completed,
            //prerequisites as the catalog words them; "" = none (then there's no small box)
            String prereqText, boolean hasPrereqs,
            //the small box: checked by hand, met automatically, and the two combined
            boolean prereqsManual, boolean prereqsAuto, boolean prereqsDone,
            //unmet prerequisite links, e.g. ["MATH 1372 or MATH 1272"]
            List<String> prereqsStillNeeded) {}

    public record TakenCourseView(long id, String name, int credits) {}
}
