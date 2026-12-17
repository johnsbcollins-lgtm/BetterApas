package users.template.MajorReqs;

import java.util.List;

//What the API sends to the frontend: a plain snapshot, instead of the entities (which link to User)
public record RequirementsView(
        //one or more, all in the same college, in the order picked
        List<String> majorNames, String collegeName, String collegeFullName,
        //the college's groups, then courses shared by several majors (listed once), then "<major> Specific Courses"
        List<GroupView> groups,
        //"Class Substitutes": the user's required courses that other courses can replace, in list order
        List<SubstitutionView> substitutions,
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
            //the big box: checked by hand, or done by substitution (see substitutedBy)
            boolean completed,
            //prerequisites as the catalog words them; "" = none (then there's no small box)
            String prereqText, boolean hasPrereqs,
            //the small box: checked by hand, met automatically, and the two combined
            boolean prereqsManual, boolean prereqsAuto, boolean prereqsDone,
            //unmet prerequisite links, e.g. ["MATH 1372 or MATH 1272"]
            List<String> prereqsStillNeeded,
            //the replacement courses that completed it, e.g. "MATH 3283W + MATH 4707"; null if not substituted
            String substitutedBy) {}

    //One required course in the Class Substitutes box, with each way to replace it.
    //done: one option has all its courses checked, so the required course counts as completed.
    public record SubstitutionView(String code, String label, boolean done, List<SubstituteOptionView> options) {}
    //One way to replace it: every course in it is needed
    public record SubstituteOptionView(boolean met, List<ReplacementView> courses) {}
    //completed: its box is checked, or it's under "Other classes taken"
    public record ReplacementView(String code, String label, int credits, boolean completed) {}

    public record TakenCourseView(long id, String name, int credits) {}
}
