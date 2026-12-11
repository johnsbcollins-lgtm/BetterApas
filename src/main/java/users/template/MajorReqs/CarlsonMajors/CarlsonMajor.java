package users.template.MajorReqs.CarlsonMajors;

import users.template.MajorReqs.Major;

public class CarlsonMajor implements Major {
    // First array: Biz Prereqs
    //protected (not private) so subclasses like FinanceMajor can set their own values in their constructor.
    //Before, FinanceMajor declared its own fields with the same names, which hid these instead of replacing them.
    protected String[][]  reqCourses = {{"ECON 1165 – Business Economics: 4", "ACCT 2051 – Introduction to Financial Reporting: 4", 
        "BA 2551 – Business Statistics in R: 4", "BA 2051 – Modeling Business Scenarios in Excel: 2"},

        //2nd array: Maroon Block
        {"MKTG 3001 – Principles of Marketing: 3", "IDSC 3001 – Information Systems & Digital Transformation: 3", 
        "ACCT 3001 – Strategic Management Accounting: 3","BA 3001 – Race, Power & Justice in Business: 3"}, 

        //3rd Array: Gold Block
        {"FINA 3001 – Finance Fundamentals: 3", "MGMT 3004 – Strategic Management: 3", "SCO 3001 – Sustainable Supply Chain & Operations: 3",
            "HRIR 3021 – Human Capital Management: 3"}, 
        //4th Array: Additional Course Work
        {"BA 1011 – Leading Self & Teams: 2", "BA 1021 – Design Your Life: 1", "BA 2021 – Design Your Career: 1", 
        "BA 2005 – Business Ethics, Corporate Responsibility & Sustainability: 3", "BA 2062 – Impact Lab: Problem Solving: 1", 
        "BA 3051 – Data-Driven Business Decisions: 3",
        "BA 3062 – Impact Lab in Action: 3", "BA 3551 – Business Analytics: 3", "BA 3033W – Business Communication: 3"}
        };
    protected String[] majorCourses = new String[0];
    protected int courseElecCredits = 0;
    public String[][] getReqCourses() {
        return reqCourses;
    }
    public String[] getMajorCourses() {
        return majorCourses;
    }
    //computed on demand so they always match whatever the subclass set
    public int getReqCategories() {
        return reqCourses.length;
    }
    //categories have different sizes, so this is the largest one
    public int getReqCoursesPerCategory() {
        int max = 0;
        for (String[] category : reqCourses) max = Math.max(max, category.length);
        return max;
    }
    public int getNumMajCourses() {
        return majorCourses.length;
    }
    public int getCourseElecCredits() {
        return courseElecCredits;
    }
    public String getCollegeName() {
        return "Carlson";
    }
    public String getCollegeFullName() {
        return "Carlson School of Management";
    }
    //Headings for the 4 arrays in reqCourses (prereqs, maroon block, gold block, additional coursework)
    public String[] getCategoryNames() {
        return new String[]{"Prerequisites", "Carlson Required Classes 1", "Carlson Required Classes 2", "Additional Coursework"};
    }
}
