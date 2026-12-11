package users.template.MajorReqs.CarlsonMajors;

/*
    Accounting B.S.B. (Carlson School of Management)
    Source: UMN Twin Cities Catalog, Accounting B.S.B. requirements
    https://umtc.catalog.prod.coursedog.com/programs/000420502/requirements-5zPfg
    The Carlson prerequisites, Impact Core and required courses come from CarlsonMajor.
    Not tracked as checkboxes:
        - International Experience (study abroad or a short-term program) is required.
        - One upper-division writing intensive course in the major (ACCT 5121W, below, counts).
        - CPA certification needs 150 credit hours, which can be finished after the degree.
 */
public class AccountingMajor extends CarlsonMajor {
    public AccountingMajor() {
        super();
        //Major Core Courses: all 9 required (20 credits)
        majorCourses = new String[]{
                "ACCT 5101 – Intermediate Accounting I: 4",
                "ACCT 5111 – Intermediate Accounting II: 2",
                "ACCT 5112 – Intermediate Accounting III: 2",
                "ACCT 5121W – Auditing Principles and Procedures I: 2",
                "ACCT 5122 – Auditing Principles and Procedures II: 2",
                "ACCT 5141 – Financial-Data Analytics: 2",
                "ACCT 5151 – Fundamentals of Federal Income Tax: 2",
                "ACCT 5201 – Intermediate Management Accounting: 2",
                "BLAW 3062 – Contract Law and Corporate Regulation: 2"};
        //Major Electives: at least 4 credits from ACCT 4411, 5126, 5161, 5181, 5235, 5236, 5311, 5900
        courseElecCredits = 4;
    }
}
