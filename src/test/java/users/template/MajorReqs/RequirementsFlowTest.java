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
        assertEquals(List.of("Accounting", "Applied Economics", "Chemical Engineering", "Finance", "Mechanical Engineering"),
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
        long id = userService.register(new UserRequest("flow@test.dev", "password123", "Finance")).getId();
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
        v = requirements.changeMajor(id, "Accounting");
        assertEquals("Accounting", v.majorName());
        assertEquals(14, v.checkedCourseCredits());
        assertEquals(4, v.courseElecCredits());

        //a course from another major's list is refused
        assertThrows(Exception.class, () -> requirements.setCourseCompleted(id, "ME 3331", true));
    }

    @Test
    void otherClassesTakenCountTowardPrerequisites() {
        long id = userService.register(new UserRequest("other@test.dev", "password123", "Applied Economics")).getId();
        assertFalse(course(requirements.view(id), "APEC 1102").prereqsDone());
        RequirementsView v = requirements.addTakenCourse(id, "econ 1101 Principles of Microeconomics", 4);
        assertTrue(course(v, "APEC 1102").prereqsAuto());
        assertEquals("ECON 1101", RequirementsService.courseCodeOf("econ1101"));
        assertNull(RequirementsService.courseCodeOf("Intro to Psychology"));
    }
}
