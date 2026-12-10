package users.template.MajorReqs;

import users.template.MajorReqs.CarlsonMajors.FinanceMajor;
import users.template.UserFolder.User;
import jakarta.persistence.*;

import java.util.HashMap;
@Entity
@Table(name = "requirements")
public class Requirements {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "req_seq")
    @SequenceGenerator(name = "req_seq", sequenceName = "req_seq", allocationSize = 1)
    private long id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private boolean artsHumanity;
    private boolean bioScienceLab;
    private boolean histPerspective;
    private boolean literature;
    private boolean mathThink;
    private boolean physScienceLab;
    private boolean socialScience;

    private boolean civLifeEthics;
    private boolean racePowJust;
    private boolean enviroment;
    private boolean globalPerspec;
    private boolean techSociety;
    
    //major info
    private int[][] coursesCompleted;
    private int[] majCoursesCompleted;
    private HashMap<String, Major> majorMap;
    private String majorName;
    private Major major;
    private int numMajCourses;
    private int courseElecCredits;
    public Requirements(String majorName, User user) {

        this.user = user;
        this.majorName = majorName;
        majorMap = new HashMap<>();
        majorMap.put("Finance", new FinanceMajor());
        major = majorMap.get(majorName);
        numMajCourses = major.getNumMajCourses();
        majCoursesCompleted = new int[numMajCourses];
        courseElecCredits = major.getCourseElecCredits();
        coursesCompleted = new int[major.getReqCategories()][major.getReqCoursesPerCategory()];

        artsHumanity = false;
        bioScienceLab = false;
        histPerspective = false;
        literature = false;
        mathThink = false;
        physScienceLab = false;
        socialScience = false;

        civLifeEthics = false;
        racePowJust = false;
        enviroment = false;
        globalPerspec = false;
        techSociety = false;
    }

    // Setters for Diversivied Core requirements (need all of these to be true to graduate)
    public void setArtsHumanity(boolean artsHumanity) {this.artsHumanity = artsHumanity;}
    public void setBioScienceLab(boolean bioScienceLab) {this.bioScienceLab = bioScienceLab;}
    public void setHistPerspective(boolean histPerspective) {this.histPerspective = histPerspective;}
    public void setLiterature(boolean literature) {this.literature = literature;}
    public void setMathThink(boolean mathThink) {this.mathThink = mathThink;}
    public void setPhysScienceLab(boolean physScienceLab) {this.physScienceLab = physScienceLab;}
    public void setSocialScience(boolean socialScience) {this.socialScience = socialScience;}
    //Getters for Diversivied Core
    public boolean isArtsHumanity() {return artsHumanity;}
    public boolean isBioScienceLab() {return bioScienceLab;}
    public boolean isHistPerspective() {return histPerspective;}
    public boolean isLiterature() {return literature;}
    public boolean isMathThink() {return mathThink;}
    public boolean isPhysScienceLab() {return physScienceLab;}
    public boolean isSocialScience() {return socialScience;}

    //Setters for Designated Themes, need Race Power & Justice along with 3 others
    public void setCivLifeEthics(boolean civLifeEthics) {this.civLifeEthics = civLifeEthics;}
    public void setRacePowJust(boolean racePowJust) {this.racePowJust = racePowJust;}
    public void setEnviroment(boolean enviroment) {this.enviroment = enviroment;}
    public void setGlobalPerspec(boolean globalPerspec) {this.globalPerspec = globalPerspec;}
    public void setTechSociety(boolean techSociety) {this.techSociety = techSociety;}
    //Getters for Designated Themes
    public boolean isCivLifeEthics() {return civLifeEthics;}
    public boolean isRacePowJust() {return racePowJust;}
    public boolean isEnviroment() {return enviroment;}
    public boolean isGlobalPerspec() {return globalPerspec;}
    public boolean isTechSociety() {return techSociety;}

    //Setters and Getters for Major Requirements
    public int[][] getCoursesCompleted() {return coursesCompleted;}
    public Major getMajor() {return major;}
    public String getMajorName() {return majorName;}
    public int getNumMajCourses() {return numMajCourses;}
    public int getCourseElecCredits() {return courseElecCredits;}
    public String[][] getMajorReqCourses() {return major.getReqCourses();}
    public String[] getMajorCourses() {return major.getMajorCourses();}

    public void setCourseAsCompleted(int categoryIndex, int courseIndex){
        coursesCompleted[categoryIndex][courseIndex] = 1;
    }
    public void setMajorCourseAsCompleted(int courseIndex){
        majCoursesCompleted[courseIndex] = 1;
    }
}
