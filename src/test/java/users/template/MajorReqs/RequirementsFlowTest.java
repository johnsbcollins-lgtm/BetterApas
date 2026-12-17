package users.template.MajorReqs;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import users.template.UserFolder.UserRequest;
import users.template.UserFolder.UserService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

//Runs against a real (in-memory) database built by the Flyway migrations, so it also checks the catalog data
@SpringBootTest
class RequirementsFlowTest {
    @Autowired UserService userService;
    @Autowired RequirementsService requirements;
    @Autowired CourseCatalog catalog;

    private static RequirementsView.CourseView course(RequirementsView v, String code) {
        return v.groups().stream().flatMap(g -> g.courses().stream()).filter(c -> c.code().equals(code))
                .findFirst().orElseThrow();
    }

    @Test
    void catalogHasEveryMajorWithCourses() {
        assertEquals(List.of("Accounting", "Applied Economics", "Chemical Engineering", "Computer Science", "Finance", "Mathematics", "Mechanical Engineering"),
                catalog.majorNames());
        for (String major : catalog.majorNames()) {
            List<CourseCatalog.Group> groups = catalog.groupsFor(major);
            assertTrue(groups.get(groups.size() - 1).majorSpecific(), major);
            groups.forEach(g -> assertFalse(g.courseCodes().isEmpty(), major + " / " + g.name()));
        }
        assertEquals(List.of("CLA"), catalog.colleges().stream().filter(c -> c.majors().isEmpty()).map(CourseCatalog.CollegeInfo::name).toList());
    }

    @Test
    void checkingCoursesFillsInPrerequisitesAndSurvivesMajorSwitch() {
        long id = userService.register(new UserRequest("flow@test.dev", "password123", List.of("Finance"))).getId();
        RequirementsView v = requirements.view(id);
        assertEquals(120, v.remainingCredits());
        assertFalse(course(v, "FINA 3001").prereqsDone());
        //"Carlson School student" is met by being in a Carlson major; "sophomore or junior" still needs the user
        assertTrue(course(v, "BA 1011").prereqsAuto());
        assertFalse(course(v, "MGMT 3004").prereqsDone());

        for (String code : List.of("ACCT 2051", "BA 2051", "ECON 1165", "BA 2551")) {
            v = requirements.setCourseCompleted(id, code, true);
        }
        assertEquals(120 - 14, v.remainingCredits());
        assertTrue(course(v, "FINA 3001").prereqsAuto());
        assertTrue(course(v, "FINA 3001").prereqsDone());
        assertFalse(course(v, "FINA 3001").prereqsManual());

        //Accounting shares the Carlson lists, so the checkmarks carry over
        v = requirements.setMajors(id, List.of("Accounting"));
        assertEquals(List.of("Accounting"), v.majorNames());
        assertEquals(14, v.checkedCourseCredits());
        assertEquals(4, v.courseElecCredits());

        //a course from another major's list is refused
        assertThrows(Exception.class, () -> requirements.setCourseCompleted(id, "ME 3331", true));
    }

    @Test
    void otherClassesTakenCountTowardPrerequisites() {
        long id = userService.register(new UserRequest("other@test.dev", "password123", List.of("Applied Economics"))).getId();
        assertFalse(course(requirements.view(id), "APEC 1102").prereqsDone());
        RequirementsView v = requirements.addTakenCourse(id, "econ 1101 Principles of Microeconomics", 4);
        assertTrue(course(v, "APEC 1102").prereqsAuto());
        assertEquals("ECON 1101", RequirementsService.courseCodeOf("econ1101"));
        assertNull(RequirementsService.courseCodeOf("Intro to Psychology"));
    }

    @Test
    void severalMajorsListEachCourseOnce() {
        List<String> both = List.of("Finance", "Accounting");
        List<CourseCatalog.Group> groups = catalog.groupsFor(both);
        List<String> codes = groups.stream().flatMap(g -> g.courseCodes().stream()).toList();
        assertEquals(codes.size(), codes.stream().distinct().count(), "a course is listed twice");

        //nothing either major needs goes missing
        for (String major : both) {
            catalog.groupsFor(major).forEach(g -> assertTrue(codes.containsAll(g.courseCodes()), major + " / " + g.name()));
        }
        //college groups first, each major's own group last, shared courses in between
        List<String> names = groups.stream().map(CourseCatalog.Group::name).toList();
        assertEquals(catalog.groupsFor("Finance").subList(0, 4).stream().map(CourseCatalog.Group::name).toList(), names.subList(0, 4));
        assertEquals("Accounting Specific Courses", names.get(names.size() - 1));
        assertTrue(names.contains("Finance Specific Courses"));
        groups.stream().filter(g -> g.name().endsWith("Shared Courses")).forEach(g ->
                assertEquals("Finance and Accounting Shared Courses", g.name()));

        //registering with both: elective credits add up; majors from two colleges are refused
        long id = userService.register(new UserRequest("double@test.dev", "password123", both)).getId();
        RequirementsView v = requirements.view(id);
        assertEquals(both, v.majorNames());
        assertEquals(catalog.major("Finance").orElseThrow().electiveCredits()
                + catalog.major("Accounting").orElseThrow().electiveCredits(), v.courseElecCredits());
        assertThrows(Exception.class, () -> requirements.setMajors(id, List.of("Finance", "Mechanical Engineering")));
        assertThrows(Exception.class, () -> userService.register(
                new UserRequest("mixed@test.dev", "password123", List.of("Finance", "Chemical Engineering"))));

        //dropping a major: courses only it listed disappear, and their checkmarks no longer count
        v = requirements.setCourseCompleted(id, "ACCT 5101", true);
        int withAcct = v.checkedCourseCredits();
        v = requirements.setMajors(id, List.of("Finance"));
        assertEquals(catalog.major("Finance").orElseThrow().electiveCredits(), v.courseElecCredits());
        boolean stillListed = v.groups().stream().anyMatch(g -> g.courses().stream().anyMatch(c -> c.code().equals("ACCT 5101")));
        if (!stillListed) assertEquals(withAcct - 4, v.checkedCourseCredits());
    }

    @Test
    void mathematicsSharesCalculusAndPhysicsWithMechanicalEngineering() {
        List<CourseCatalog.Group> groups = catalog.groupsFor(List.of("Mathematics", "Mechanical Engineering"));
        CourseCatalog.Group shared = groups.stream()
                .filter(g -> g.name().equals("Mathematics and Mechanical Engineering Shared Courses")).findFirst().orElseThrow();
        assertTrue(shared.courseCodes().containsAll(List.of("MATH 1371", "MATH 1372", "MATH 2373", "MATH 2374", "PHYS 1301W", "PHYS 1302W")));
        assertFalse(shared.courseCodes().contains("MATH 4603"));

        //MATH 4603 needs linear algebra and multivariable calculus; MATH 3283W allows them in the same semester
        long id = userService.register(new UserRequest("math@test.dev", "password123", List.of("Mathematics"))).getId();
        RequirementsView v = requirements.setCourseCompleted(id, "MATH 2373", true);
        assertFalse(course(v, "MATH 4603").prereqsDone());
        assertTrue(course(v, "MATH 3283W").prereqsAuto());
        v = requirements.setCourseCompleted(id, "MATH 2374", true);
        assertTrue(course(v, "MATH 4603").prereqsAuto());
        assertEquals(22, v.courseElecCredits());
    }

    @Test
    void computerScienceChainOfPrerequisites() {
        //shares calculus, physics and CSCI 1133 with Mathematics; the CSCI core is its own
        CourseCatalog.Group shared = catalog.groupsFor(List.of("Computer Science", "Mathematics")).stream()
                .filter(g -> g.name().equals("Computer Science and Mathematics Shared Courses")).findFirst().orElseThrow();
        assertEquals(List.of("MATH 1371", "MATH 1372", "CSCI 1133", "PHYS 1301W", "PHYS 1302W"), shared.courseCodes());

        long id = userService.register(new UserRequest("cs@test.dev", "password123", List.of("Computer Science"))).getId();
        RequirementsView v = requirements.view(id);
        assertEquals(23, v.courseElecCredits());
        assertFalse(course(v, "CSCI 3923").hasPrereqs());
        //CSCI 1933 needs CSCI 1133, with Calculus I allowed in the same semester if it could be taken now;
        //MATH 1371 needs a placement test, which only the manual box can say
        v = requirements.setCourseCompleted(id, "CSCI 1133", true);
        assertFalse(course(v, "CSCI 1933").prereqsDone());
        v = requirements.setPrereqsChecked(id, "MATH 1371", true);
        assertTrue(course(v, "CSCI 1933").prereqsAuto());
        assertFalse(course(v, "CSCI 2041").prereqsDone());
        for (String code : List.of("MATH 1371", "CSCI 1933", "CSCI 2011")) v = requirements.setCourseCompleted(id, code, true);
        assertTrue(course(v, "CSCI 2041").prereqsAuto());
        assertTrue(course(v, "CSCI 4041").prereqsAuto());
        assertEquals(List.of("CSCI 2021", "CSCI 2041"), course(v, "CSCI 3081W").prereqsStillNeeded());
    }
}
