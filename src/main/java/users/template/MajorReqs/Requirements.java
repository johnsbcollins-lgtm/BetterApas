package users.template.MajorReqs;

import users.template.MajorReqs.CarlsonMajors.FinanceMajor;
import users.template.UserFolder.User;
import jakarta.persistence.*;

import java.util.HashMap;
import java.util.List;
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
    //Stored as text columns via IntArrayConverters (the database can't hold Java arrays directly)
    @Convert(converter = IntArrayConverters.Matrix.class)
    @Column(length = 1000)
    private int[][] coursesCompleted;
    @Convert(converter = IntArrayConverters.Array.class)
    @Column(length = 1000)
    private int[] majCoursesCompleted;
    //@Transient = not saved to the database. The Major object is rebuilt from majorName after loading.
    @Transient
    private HashMap<String, Major> majorMap;
    private String majorName;
    @Transient
    private Major major;
    private int numMajCourses;
    //elective credits this user still needs; starts at the major's requirement, then edited manually
    private int courseElecCredits;
    //total credits this user still needs to graduate, edited manually.
    //columnDefinition gives the column a default so it can be added to a table that already has rows
    //(a plain int becomes "not null", which the database refuses to add to existing rows without a default)
    @Column(nullable = false, columnDefinition = "integer default 120")
    private int remainingCredits;
    public static final int DEFAULT_TOTAL_CREDITS = 120;

    //JPA needs a no-arg constructor to create the object when it loads a row
    protected Requirements() {}

    public Requirements(String majorName, User user) {

        this.user = user;
        changeMajor(majorName);
        remainingCredits = DEFAULT_TOTAL_CREDITS;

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
    public int getRemainingCredits() {return remainingCredits;}

    //Credit counts are only changed by hand (not by ticking course boxes). Never allowed below zero.
    public void setRemainingCredits(int remainingCredits) {
        if (remainingCredits < 0) throw new IllegalArgumentException("Remaining credits can't be negative");
        this.remainingCredits = remainingCredits;
    }
    public void setCourseElecCredits(int courseElecCredits) {
        if (courseElecCredits < 0) throw new IllegalArgumentException("Elective credits can't be negative");
        this.courseElecCredits = courseElecCredits;
    }
    public int[] getMajCoursesCompleted() {return majCoursesCompleted;}
    public void setCourseAsCompleted(int categoryIndex, int courseIndex, boolean completed){
        if (categoryIndex < 0 || categoryIndex >= coursesCompleted.length
                || courseIndex < 0 || courseIndex >= coursesCompleted[categoryIndex].length) {
            throw new IllegalArgumentException("No such course");
        }
        coursesCompleted[categoryIndex][courseIndex] = completed ? 1 : 0;
    }
    public void setMajorCourseAsCompleted(int courseIndex, boolean completed){
        if (courseIndex < 0 || courseIndex >= majCoursesCompleted.length) {
            throw new IllegalArgumentException("No such course");
        }
        majCoursesCompleted[courseIndex] = completed ? 1 : 0;
    }

    //@PostLoad runs after JPA loads this row, so the transient Major object is rebuilt every time
    @PostLoad
    private void loadMajor() {
        majorMap = buildMajorMap();
        major = majorMap.get(majorName);
        if (major == null) {
            throw new IllegalArgumentException("Unknown major: " + majorName);
        }
    }

    //The one place supported majors are listed. Add new majors here.
    private static HashMap<String, Major> buildMajorMap() {
        HashMap<String, Major> map = new HashMap<>();
        map.put("Finance", new FinanceMajor());
        return map;
    }

    //Names of the majors the app supports, alphabetically (used by the frontend's dropdowns)
    public static List<String> supportedMajors() {
        return buildMajorMap().keySet().stream().sorted().toList();
    }

    //Switch to a different major. Course progress is reset (the course lists are different), and elective
    //credits reset to the new major's requirement. Total remaining credits are left alone.
    public void changeMajor(String newMajorName) {
        if (!buildMajorMap().containsKey(newMajorName)) {
            throw new IllegalArgumentException("Unknown major: " + newMajorName);
        }
        majorName = newMajorName;
        loadMajor();
        numMajCourses = major.getNumMajCourses();
        majCoursesCompleted = new int[numMajCourses];
        courseElecCredits = major.getCourseElecCredits();
        //one row per category, each sized to that category's course list (the lists are different lengths)
        String[][] reqCourses = major.getReqCourses();
        coursesCompleted = new int[reqCourses.length][];
        for (int i = 0; i < reqCourses.length; i++) {
            coursesCompleted[i] = new int[reqCourses[i].length];
        }
    }
}
