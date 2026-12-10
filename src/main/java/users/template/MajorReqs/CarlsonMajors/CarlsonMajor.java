package users.template.MajorReqs.CarlsonMajors;

import jakarta.persistence.criteria.CriteriaBuilder.In;
import users.template.MajorReqs.Major;

public class CarlsonMajor implements Major {
    // First array: Biz Prereqs
    private String[][]  reqCourses = {{"ECON 1165 – Business Economics: 4", "ACCT 2051 – Financial Reporting: 4", 
        "BA 2551 – Business Statistics in R: 4", "BA 2051 – Modeling Business Scenarios in Excel: 2"},

        //2nd array: Maroon Block
        {"MKTG 3001 – Principles of Marketing: 3", "IDSC 3001 – Information Systems & Digital Transformation: 3", 
        "ACCT 3001 – Managerial Accounting: 3","BA 3001 – Race, Power & Justice in Business: 3"}, 

        //3rd Array: Gold Block
        {"FINA 3001 – Finance Fundamentals: 3", "MGMT 3004 – Strategic Management: 3", "SCO 3001 – Sustainable Supply Chain & Operations: 3",
            "HRIR 3021 – Human Capital Management: 3"}, 
        //4th Array: Additional Course Work
        {"BA 1011 – Leading Self & Teams: 2", "BA 1021 – Design Your Life: 1", "BA 2021 – Design Your Career: 1", 
        "BA 2005 – Business Ethics, Corporate Responsibility & Sustainability: 3", "BA 2062 – Impact Lab: Problem-Solving: 2", 
        "BA 3051 – Data-Driven Business Decisions: 3",
        "BA 3062 – Impact Lab: In Action: 2", "BA 3551 – Business Analytics: 3", "BA 3033W – Business Communication: 3"}
        };
    private String[] majorCourses = new String[5];

    private int reqCategories = reqCourses.length;
    private int reqCoursesPerCategory = reqCourses[0].length;
    private int numMajCourses = majorCourses.length;
    private int courseElecCredits = 0;
    public String[][] getReqCourses() {
        return reqCourses;
    }
    public String[] getMajorCourses() {
        return majorCourses;
    }
    public int getReqCategories() {
        return reqCategories;
    }
    public int getReqCoursesPerCategory() {
        return reqCoursesPerCategory;
    }
    public int getNumMajCourses() {
        return numMajCourses;
    }
    public int getCourseElecCredits() {
        return courseElecCredits;
    }
}
