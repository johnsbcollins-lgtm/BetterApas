package users.template.MajorReqs.CFANSMajors;

/*
    Applied Economics B.S. (College of Food, Agricultural and Natural Resource Sciences)
    Applied economics uses economic tools to study real-world decisions about food, agriculture, natural
    resources, business, trade and public policy.
    Source: UMN Twin Cities Catalog, Applied Economics B.S. requirements
    https://umtc.catalog.prod.coursedog.com/programs/008320130/requirements-5zPfg
    and the sample plan https://sampleplan.umn.edu/twin-cities/applied-economics-bs
    The CFANS Experiential and Interdisciplinary Learning requirements come from CFANSMajor.
    Where the catalog allows a choice, the sample plan's course is listed and the alternatives noted here:
        MATH 1142 or MATH 1271;  STAT 3011 or BA 2551;  APEC 1101 or ECON 1101;  APEC 1102 or ECON 1102
        APEC 1001 or CFAN 3201;  APEC 3002 or APEC 3003;  APEC 4221W or APEC 4821W
        Communication core (10 credits): AECM 2421W or COMM 1101; WRIT 3562W; AECM 3431 or COMM 3422/3441,
        WRIT 3029W or WRIT 3441
    Not tracked as checkboxes: one upper-division writing intensive course in the major (APEC 4221W counts),
    and at least 14 upper-division major credits taken on the Twin Cities campus.
 */
public class AppliedEconomicsMajor extends CFANSMajor {
    public AppliedEconomicsMajor() {
        super();
        majorCourses = new String[]{
                //Mathematics and statistics
                "MATH 1142 – Short Calculus: 4",
                "STAT 3011 – Introduction to Statistical Analysis: 4",
                //Applied Economics core (23 credits)
                "APEC 1001 – Orientation to Applied Economics: 1",
                "APEC 1201 – Applications of Excel in Economics and Management: 1",
                "APEC 1101 – Principles of Microeconomics: 4",
                "APEC 1102 – Principles of Macroeconomics: 3",
                "APEC 3001 – Applied Microeconomics: Consumers, Producers, and Markets: 4",
                "APEC 3002 – Managerial Economics: 4",
                "APEC 3006 – Applied Macroeconomics: Government and the Economy: 3",
                "APEC 4221W – Applied Economics Capstone: 3",
                //Communication core (10 credits)
                "AECM 2421W – Professional Communication for Agriculture, Food, and the Environment: 3",
                "WRIT 3562W – Technical and Professional Writing: 4",
                "AECM 3431 – Communicating Food, Agriculture & Environmental Science to the Public: 3"};
        //Sub-plan (required): at least 12 credits from one of Development and Trade, Economics of Entrepreneurship,
        //Applied Economics and Policy, Food Systems, Natural Resource and Environmental Sustainability, or Individualized
        courseElecCredits = 12;
    }
}
