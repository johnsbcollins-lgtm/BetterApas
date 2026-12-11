package users.template.MajorReqs;

import java.util.Map;

/*
    Prerequisites for every course the app lists, keyed by course code ("ACCT 5101").
    Source: UMN Twin Cities Catalog (umtc.catalog.prod.coursedog.com), each course's "Requirements" /
    "prereq" field, checked December 2026. Wording is shortened from the catalog; "can be concurrent" means
    the catalog allows taking it in the same term.
    A course with no entry (or "") has no prerequisites listed in the catalog, so the app shows no checkbox for it.
 */
public final class Prerequisites {
    private Prerequisites() {}

    //Impact Core courses that list no prerequisite of their own still need these before you can enroll in I-Core
    private static final String ICORE = "Impact Core entry: ECON 1165 or ECON 1101, ACCT 2051, BA 2551, BA 2051";

    private static final Map<String, String> PREREQS = Map.ofEntries(
            //---- Carlson: prerequisites ----
            Map.entry("ECON 1165", ""),
            Map.entry("ACCT 2051", ""),
            Map.entry("BA 2551", "MATH 1031 (College Algebra) or equivalent"),
            Map.entry("BA 2051", ""),
            //---- Carlson: Maroon Impact Core ----
            Map.entry("MKTG 3001", "ECON 1101 or ECON 1165"),
            Map.entry("IDSC 3001", ICORE),
            Map.entry("ACCT 3001", "ACCT 2051 (or ACCT 2050)"),
            Map.entry("BA 3001", "Carlson School student"),
            //---- Carlson: Gold Impact Core ----
            Map.entry("FINA 3001", "ACCT 2051; BA 2051; ECON 1101 or ECON 1165; BA 2551 or STAT 3011"),
            Map.entry("MGMT 3004", "Carlson School student, sophomore or junior"),
            Map.entry("SCO 3001", ICORE),
            Map.entry("HRIR 3021", ICORE),
            //---- Carlson: additional coursework ----
            Map.entry("BA 1011", "Carlson School student"),
            Map.entry("BA 1021", "Carlson School student"),
            Map.entry("BA 2021", "Carlson School student"),
            Map.entry("BA 2005", "Carlson School student"),
            Map.entry("BA 2062", ""),
            Map.entry("BA 3051", "Carlson School student"),
            Map.entry("BA 3062", "BA 1011, BA 2062, not a first-year student, Carlson School student"),
            Map.entry("BA 3551", "Carlson School student"),
            Map.entry("BA 3033W", "First-Year Writing; Carlson major or non-degree"),
            //---- Finance ----
            Map.entry("ACCT 5101", "Accounting student group; Carlson undergraduate (or management minor / business economics major)"),
            Map.entry("FINA 4121", "FINA 3001; Carlson major (or management minor, actuarial science, or business economics major)"),
            Map.entry("FINA 4221", "FINA 3001; Carlson major (or management minor, actuarial science, or business economics major)"),
            Map.entry("FINA 4321", "FINA 3001; Carlson major (or management minor or business economics major)"),
            Map.entry("FINA 4422", "FINA 4221 and ACCT 5101 (both can be concurrent); Carlson major"),
            Map.entry("FINA 4522", "FINA 3001, FINA 4121, FINA 4321 (can be concurrent); Carlson major"),
            //---- Accounting ----
            Map.entry("ACCT 5111", "ACCT 5101"),
            Map.entry("ACCT 5112", "ACCT 5101, ACCT 5111 (can be concurrent)"),
            Map.entry("ACCT 5121W", "ACCT 5101"),
            Map.entry("ACCT 5122", "ACCT 5121W (can be concurrent)"),
            Map.entry("ACCT 5141", "BA 2551 or STAT 3011; ACCT 2051"),
            Map.entry("ACCT 5151", "ACCT 2051; Carlson major"),
            Map.entry("ACCT 5201", "ACCT 3001; Carlson major"),
            Map.entry("BLAW 3062", ""),
            //---- CSE ----
            Map.entry("CSE 1001", "CSE first-year student"),
            //---- CLA ----
            Map.entry("CLA 1001", "CLA first-year student"),
            Map.entry("CLA 1002", "CLA first-year student"),
            Map.entry("CLA 3002", ""),
            //---- Mechanical Engineering ----
            Map.entry("MATH 1371", "CSE student; math placement test or MATH 1151/1155 with C- or better"),
            Map.entry("MATH 1372", "MATH 1371 with C- or better; CSE student"),
            Map.entry("MATH 2374", "MATH 1372 (or 1272) with C- or better; CSE student"),
            Map.entry("MATH 2373", "MATH 1372 (or 1272) with C- or better; CSE student"),
            Map.entry("PHYS 1301W", ""),
            Map.entry("PHYS 1302W", "PHYS 1301W; MATH 1372 (can be concurrent)"),
            Map.entry("CHEM 1071", "CHEM 1065 (taken concurrently; register for 1065 first)"),
            Map.entry("CHEM 1065", "CHEM 1071 or 1061 taken concurrently"),
            Map.entry("AEM 2021", "PHYS 1301W; MATH 2374 (can be concurrent); CSE student"),
            Map.entry("MATS 2001", "PHYS 1301W, MATH 1372, CHEM 1071/1065; pre-ME or ME major"),
            Map.entry("MATS 2002", "MATS 2001 (can be concurrent); pre-ME or ME major"),
            Map.entry("ME 3331", "CHEM 1071 (or 1061), CHEM 1065, PHYS 1301W; CSE student"),
            Map.entry("ME 2021", "MATH 1372 (can be concurrent); CSE student"),
            Map.entry("AEM 3031", "AEM 2021, MATH 2374, MATH 2373 (can be concurrent); CSE student"),
            Map.entry("EE 3005", "MATH 2373 (or 2243), PHYS 1302W"),
            Map.entry("EE 3006", "EE 3005 (can be concurrent)"),
            Map.entry("IE 3521", "MATH 1372"),
            Map.entry("ME 2011", "CSE pre-major or ME upper division"),
            Map.entry("ME 3221", "ME 2011, AEM 3031, MATS 2001; ME upper division"),
            Map.entry("ME 3222", "ME 3221 (can be concurrent), CSCI 1113 or ME 2021; ME upper division"),
            Map.entry("ME 3281", "AEM 2021, MATH 2373; ME upper division"),
            Map.entry("ME 3332", "ME 3331, MATH 2373; CSE student"),
            Map.entry("ME 3333", "ME 3332; ME upper division"),
            Map.entry("ME 4031W", "IE 3521; ME upper division"),
            Map.entry("ME 4053", "ME 3221, 3222, 3281, 3331, 3332, 3333"),
            Map.entry("ME 4054W", "ME 2011, 3221, 3222, 3281, 3331, 3332, 3333, 4031W; AEM 2021, AEM 3031; EE 3005"));

    //The code at the start of a course string, e.g. "ACCT 5101" from "ACCT 5101 – Intermediate Accounting I: 4"
    public static String codeOf(String course) {
        int dash = course.indexOf(" – ");
        return (dash < 0 ? course : course.substring(0, dash)).trim();
    }

    //Prerequisite text for a course string, or "" if the catalog lists none
    public static String of(String course) {
        return PREREQS.getOrDefault(codeOf(course), "");
    }

    //Every code above, so a test can check that each listed course has an entry
    public static boolean isKnown(String course) {
        return PREREQS.containsKey(codeOf(course));
    }
}
