package users.template.MajorReqs;

import org.junit.jupiter.api.Test;
import users.template.MajorReqs.CLAMajors.CLAMajor;
import users.template.MajorReqs.CSEMajors.MechanicalEngineeringMajor;
import users.template.MajorReqs.CSEMajors.ChemicalEngineeringMajor;
import users.template.MajorReqs.CFANSMajors.AppliedEconomicsMajor;
import users.template.MajorReqs.CarlsonMajors.AccountingMajor;
import users.template.MajorReqs.CarlsonMajors.FinanceMajor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

//Every course the app lists needs an entry in Prerequisites (even "" for none), so a new course can't be
//added without someone checking the catalog for its prerequisites.
class PrerequisitesTest {
    @Test
    void everyListedCourseHasPrerequisiteEntry() {
        List<String> missing = new ArrayList<>();
        for (Major major : List.of(new FinanceMajor(), new AccountingMajor(), new MechanicalEngineeringMajor(), new CLAMajor(),
                new ChemicalEngineeringMajor(), new AppliedEconomicsMajor())) {
            for (String[] category : major.getReqCourses())
                for (String course : category) if (!Prerequisites.isKnown(course)) missing.add(course);
            for (String course : major.getMajorCourses()) if (!Prerequisites.isKnown(course)) missing.add(course);
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void codeOfReadsCourseCode() {
        assertEquals("ACCT 5121W", Prerequisites.codeOf("ACCT 5121W – Auditing Principles and Procedures I: 2"));
    }
}
