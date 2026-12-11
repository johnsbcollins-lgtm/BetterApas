package users.template.MajorReqs;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

//The automatic "prerequisites done" rule, on a small made-up catalog (no database needed)
class PrereqResolverTest {
    private static CourseCatalog.Link req(String code) { return new CourseCatalog.Link(code, false); }
    private static CourseCatalog.Link sameSemester(String code) { return new CourseCatalog.Link(code, true); }

    //course -> prerequisite text ("" = none)
    private static final Map<String, String> TEXT = Map.of(
            "ACCT 2051", "", "ECON 1165", "",
            "ACCT 5101", "Accounting student group",                  //conditions only, no links
            "ACCT 5111", "ACCT 5101",
            "FINA 3001", "ACCT 2051; ECON 1101 or ECON 1165",
            "FINA 4221", "FINA 3001",
            "FINA 4422", "FINA 4221 and ACCT 5101 (can be concurrent)",
            "CHEM 1071", "CHEM 1065 (concurrent)", "CHEM 1065", "CHEM 1071 (concurrent)",
            "BA 1011", "Carlson School student");
    private static final Map<String, List<List<CourseCatalog.Link>>> LINKS = Map.of(
            "ACCT 5111", List.of(List.of(req("ACCT 5101"))),
            "FINA 3001", List.of(List.of(req("ACCT 2051")), List.of(req("ECON 1101"), req("ECON 1165"))),
            "FINA 4221", List.of(List.of(req("FINA 3001"))),
            "FINA 4422", List.of(List.of(sameSemester("FINA 4221")), List.of(sameSemester("ACCT 5101"))),
            "CHEM 1071", List.of(List.of(sameSemester("CHEM 1065"))),
            "CHEM 1065", List.of(List.of(sameSemester("CHEM 1071"))));

    //BA 1011's prerequisite is only being in Carlson
    private static final Map<String, String> COLLEGE = Map.of("BA 1011", "Carlson");

    private static PrereqResolver resolver(Set<String> completed, Set<String> manual) {
        return resolver("Carlson", completed, manual);
    }

    private static PrereqResolver resolver(String userCollege, Set<String> completed, Set<String> manual) {
        return new PrereqResolver(TEXT::get, code -> LINKS.getOrDefault(code, List.of()), COLLEGE::get, userCollege,
                completed, manual);
    }

    @Test
    void noPrerequisitesMeansDoneButNotAuto() {
        PrereqResolver r = resolver(Set.of(), Set.of());
        assertTrue(r.isDone("ACCT 2051"));
        assertFalse(r.isAuto("ACCT 2051"));
    }

    @Test
    void linkedCourseMustBeCompleted() {
        assertFalse(resolver(Set.of(), Set.of()).isDone("ACCT 5111"));
        assertTrue(resolver(Set.of("ACCT 5101"), Set.of()).isAuto("ACCT 5111"));
    }

    @Test
    void everyGroupNeededAndAnyAlternativeMeetsAGroup() {
        assertFalse(resolver(Set.of("ACCT 2051"), Set.of()).isAuto("FINA 3001"));
        assertTrue(resolver(Set.of("ACCT 2051", "ECON 1165"), Set.of()).isAuto("FINA 3001"));
        assertEquals(List.of("ECON 1101 or ECON 1165"), resolver(Set.of("ACCT 2051"), Set.of()).stillNeeded("FINA 3001"));
    }

    @Test
    void conditionsOnlyCourseIsManual() {
        assertFalse(resolver(Set.of(), Set.of()).isDone("ACCT 5101"));
        assertTrue(resolver(Set.of(), Set.of("ACCT 5101")).isDone("ACCT 5101"));
        assertFalse(resolver(Set.of(), Set.of("ACCT 5101")).isAuto("ACCT 5101"));
    }

    @Test
    void manualCheckCountsEvenWhenLinksAreNotMet() {
        PrereqResolver r = resolver(Set.of(), Set.of("ACCT 5111"));
        assertTrue(r.isDone("ACCT 5111"));
        assertFalse(r.isAuto("ACCT 5111"));
    }

    @Test
    void sameSemesterLinkNeedsThatCourseToBeTakeableNow() {
        //FINA 4221 can't be taken yet (FINA 3001 not done), so FINA 4422 can't either
        assertFalse(resolver(Set.of(), Set.of("ACCT 5101")).isAuto("FINA 4422"));
        //FINA 3001 done -> FINA 4221 takeable; ACCT 5101 prerequisites checked by hand -> takeable
        assertTrue(resolver(Set.of("FINA 3001"), Set.of("ACCT 5101")).isAuto("FINA 4422"));
    }

    @Test
    void coursesTakenTogetherMeetEachOther() {
        PrereqResolver r = resolver(Set.of(), Set.of());
        assertTrue(r.isAuto("CHEM 1071"));
        assertTrue(r.isAuto("CHEM 1065"));
    }

    @Test
    void collegeOnlyPrerequisiteIsMetByBeingInThatCollege() {
        assertTrue(resolver("Carlson", Set.of(), Set.of()).isAuto("BA 1011"));
        assertTrue(resolver("Carlson", Set.of(), Set.of()).isDone("BA 1011"));
        PrereqResolver cse = resolver("CSE", Set.of(), Set.of());
        assertFalse(cse.isDone("BA 1011"));
        assertEquals(List.of("being a Carlson student"), cse.stillNeeded("BA 1011"));
    }
}
