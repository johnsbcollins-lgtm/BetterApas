package users.template.MajorReqs.CarlsonMajors;

public class FinanceMajor extends CarlsonMajor{
    public FinanceMajor() {
        super();
        //assign the inherited fields (don't redeclare them, or the parent's getters won't see these values)
        courseElecCredits = 8;
        majorCourses = new String[]{"ACCT 5101 – Intermediate Accounting I: 4", "FINA 4121 – Financial Markets & Interest Rates: 2",
            "FINA 4221 – Principles of Corporate Finance: 2", "FINA 4321 – Portfolio Management: 2", "FINA 4422 – Financial Modeling: 2",
            "FINA 4522 – Options & Derivatives I: 2"};
    }
}
