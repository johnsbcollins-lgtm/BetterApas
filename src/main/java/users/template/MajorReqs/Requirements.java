package users.template.MajorReqs;

import users.template.MajorReqs.CLAMajors.CLAMajor;
import users.template.MajorReqs.CSEMajors.CSEMajor;
import users.template.MajorReqs.CSEMajors.MechanicalEngineeringMajor;
import users.template.MajorReqs.CSEMajors.ChemicalEngineeringMajor;
import users.template.MajorReqs.CFANSMajors.AppliedEconomicsMajor;
import users.template.MajorReqs.CFANSMajors.CFANSMajor;
import users.template.MajorReqs.CarlsonMajors.AccountingMajor;
import users.template.MajorReqs.CarlsonMajors.CarlsonMajor;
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

    //Writing Intensive Class Requirements
    //"boolean default false" lets the database add these columns to a table that already has rows
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean FirstYearWritingRequirement;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean GeneralWritingRequirement;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean GeneralUpperDivisionWritingRequirement;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean UpperDivisionWritingRequirementWithinMajor;
    
    //major info
    //Stored as text columns via IntArrayConverters (the database can't hold Java arrays directly)
    @Convert(converter = IntArrayConverters.Matrix.class)
    @Column(length = 1000)
    private int[][] coursesCompleted;
    @Convert(converter = IntArrayConverters.Array.class)
    @Column(length = 1000)
    private int[] majCoursesCompleted;
    //"I've done the prerequisites" checkboxes, same shape as the two arrays above (1 = checked).
    //Nullable so the columns can be added to existing rows; fitPrereqArrays() fills them in after loading.
    @Convert(converter = IntArrayConverters.Matrix.class)
    @Column(length = 1000)
    private int[][] prereqsCompleted;
    @Convert(converter = IntArrayConverters.Array.class)
    @Column(length = 1000)
    private int[] majPrereqsCompleted;
    //@Transient = not saved to the database. The Major object is rebuilt from majorName after loading.
    @Transient
    private HashMap<String, Major> majorMap;
    private String majorName;
    @Transient
    private Major major;
    private int numMajCourses;
    //elective credits this user still needs; starts at the major's requirement, then edited manually
    private int courseElecCredits;
    //Total credits this user still needs to graduate. Never set directly: it's always recalculated as
    //120 - (checked course credits + other classes taken + transfer/PSEO/AP credits), so unchecking a course or
    //deleting a class automatically gives back exactly what it removed. See recalculateRemainingCredits().
    //columnDefinition gives the column a default so it can be added to a table that already has rows
    //(a plain int becomes "not null", which the database refuses to add to existing rows without a default)
    @Column(nullable = false, columnDefinition = "integer default 120")
    private int remainingCredits;
    //Credits from transferring, PSEO/dual enrollment, and AP tests, entered as one number
    @Column(nullable = false, columnDefinition = "integer default 0")
    private int transferCredits;
    public static final int DEFAULT_TOTAL_CREDITS = 120;

    //JPA needs a no-arg constructor to create the object when it loads a row
    protected Requirements() {}

    public Requirements(String majorName, User user) {

        this.user = user;
        changeMajor(majorName);
        remainingCredits = DEFAULT_TOTAL_CREDITS;

        //Diversified Core
        artsHumanity = false;
        bioScienceLab = false;
        histPerspective = false;
        literature = false;
        mathThink = false;
        physScienceLab = false;
        socialScience = false;

        //Designated Themes
        civLifeEthics = false;
        racePowJust = false;
        enviroment = false;
        globalPerspec = false;
        techSociety = false;

        //Writing Requirements
        FirstYearWritingRequirement = false;
        GeneralWritingRequirement = false;
        GeneralUpperDivisionWritingRequirement = false;
        UpperDivisionWritingRequirementWithinMajor = false;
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

    //Setters for Writing Requirements, need all of these to graduate
    public void setFirstYearWritingRequirement(boolean firstYearWritingRequirement) {FirstYearWritingRequirement = firstYearWritingRequirement;}
    public void setGeneralWritingRequirement(boolean generalWritingRequirement) {GeneralWritingRequirement = generalWritingRequirement;}
    public void setGeneralUpperDivisionWritingRequirement(boolean generalUpperDivisionWritingRequirement) {GeneralUpperDivisionWritingRequirement = generalUpperDivisionWritingRequirement;}
    public void setUpperDivisionWritingRequirementWithinMajor(boolean upperDivisionWritingRequirementWithinMajor) {UpperDivisionWritingRequirementWithinMajor = upperDivisionWritingRequirementWithinMajor;}
    //Getters for Writing Requirements
    public boolean isFirstYearWritingRequirement() {return FirstYearWritingRequirement;}
    public boolean isGeneralWritingRequirement() {return GeneralWritingRequirement;}
    public boolean isGeneralUpperDivisionWritingRequirement() {return GeneralUpperDivisionWritingRequirement;}
    public boolean isUpperDivisionWritingRequirementWithinMajor() {return UpperDivisionWritingRequirementWithinMajor;}

    //Setters and Getters for Major Requirements
    public int[][] getCoursesCompleted() {return coursesCompleted;}
    public Major getMajor() {return major;}
    public String getMajorName() {return majorName;}
    public int getNumMajCourses() {return numMajCourses;}
    public int getCourseElecCredits() {return courseElecCredits;}
    public String[][] getMajorReqCourses() {return major.getReqCourses();}
    public String[] getMajorCourses() {return major.getMajorCourses();}
    public long getId() {return id;}
    public int getRemainingCredits() {return remainingCredits;}
    public int getTransferCredits() {return transferCredits;}
    public void setTransferCredits(int transferCredits) {
        if (transferCredits < 0) throw new IllegalArgumentException("Transfer credits can't be negative");
        this.transferCredits = transferCredits;
    }

    //---- Credit math ----
    //Course strings end with ": <credits>", e.g. "FINA 3001 – Finance Fundamentals: 3"
    private static final java.util.regex.Pattern CREDITS = java.util.regex.Pattern.compile(":\\s*(\\d+)\\s*$");
    public static int courseCredits(String course) {
        if (course == null) return 0;
        java.util.regex.Matcher m = CREDITS.matcher(course);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
    //Credits from every checked box in the major's course lists
    public int checkedCourseCredits() {
        int total = 0;
        String[][] reqCourses = major.getReqCourses();
        for (int cat = 0; cat < coursesCompleted.length && cat < reqCourses.length; cat++) {
            for (int i = 0; i < coursesCompleted[cat].length && i < reqCourses[cat].length; i++) {
                if (coursesCompleted[cat][i] == 1) total += courseCredits(reqCourses[cat][i]);
            }
        }
        String[] majorCourses = major.getMajorCourses();
        for (int i = 0; i < majCoursesCompleted.length && i < majorCourses.length; i++) {
            if (majCoursesCompleted[i] == 1) total += courseCredits(majorCourses[i]);
        }
        return total;
    }
    //otherClassCredits = sum of the "other classes taken" the user entered (stored in TakenCourse rows)
    public int calculateRemainingCredits(int otherClassCredits) {
        return Math.max(0, DEFAULT_TOTAL_CREDITS - (checkedCourseCredits() + otherClassCredits + transferCredits));
    }
    public void recalculateRemainingCredits(int otherClassCredits) {
        remainingCredits = calculateRemainingCredits(otherClassCredits);
    }

    //---- Liberal Education requirements (true/false only, no credits) ----
    public record GenEdItem(String key, String label, boolean completed) {}

    public List<GenEdItem> getDiversifiedCore() {
        return List.of(
                new GenEdItem("artsHumanity", "Arts/Humanities", artsHumanity),
                new GenEdItem("bioScienceLab", "Biological Sciences (with lab)", bioScienceLab),
                new GenEdItem("histPerspective", "Historical Perspectives", histPerspective),
                new GenEdItem("literature", "Literature", literature),
                new GenEdItem("mathThink", "Mathematical Thinking", mathThink),
                new GenEdItem("physScienceLab", "Physical Sciences (with lab)", physScienceLab),
                new GenEdItem("socialScience", "Social Sciences", socialScience));
    }
    //Race, Power & Justice is listed first because it's the one that's always required
    public List<GenEdItem> getThematicCore() {
        return List.of(
                new GenEdItem("racePowJust", "Race, Power, and Justice in the United States (required)", racePowJust),
                new GenEdItem("civLifeEthics", "Civic Life and Ethics", civLifeEthics),
                new GenEdItem("environment", "Environment", enviroment),
                new GenEdItem("globalPerspec", "Global Perspectives", globalPerspec),
                new GenEdItem("techSociety", "Technology and Society", techSociety));
    }
    public List<GenEdItem> getWritingRequirements() {
        return List.of(
                new GenEdItem("firstYearWriting", "First-Year Writing", FirstYearWritingRequirement),
                new GenEdItem("generalWriting", "Writing Intensive (any level)", GeneralWritingRequirement),
                new GenEdItem("upperDivisionWriting", "Upper-Division Writing Intensive", GeneralUpperDivisionWritingRequirement),
                new GenEdItem("upperDivisionWritingInMajor", "Upper-Division Writing Intensive in Major", UpperDivisionWritingRequirementWithinMajor));
    }
    public boolean isDiversifiedCoreComplete() {
        return getDiversifiedCore().stream().allMatch(GenEdItem::completed);
    }
    //Thematic core: Race, Power & Justice is required, plus any 3 of the other 4 themes
    public static final int OTHER_THEMES_REQUIRED = 3;
    public boolean isThematicCoreComplete() {
        int others = (civLifeEthics ? 1 : 0) + (enviroment ? 1 : 0) + (globalPerspec ? 1 : 0) + (techSociety ? 1 : 0);
        return racePowJust && others >= OTHER_THEMES_REQUIRED;
    }
    public boolean isWritingComplete() {
        return getWritingRequirements().stream().allMatch(GenEdItem::completed);
    }
    //Tick or untick one Liberal Education requirement by its key (the keys used in the lists above)
    public void setGenEd(String key, boolean completed) {
        switch (key) {
            case "artsHumanity" -> artsHumanity = completed;
            case "bioScienceLab" -> bioScienceLab = completed;
            case "histPerspective" -> histPerspective = completed;
            case "literature" -> literature = completed;
            case "mathThink" -> mathThink = completed;
            case "physScienceLab" -> physScienceLab = completed;
            case "socialScience" -> socialScience = completed;
            case "racePowJust" -> racePowJust = completed;
            case "civLifeEthics" -> civLifeEthics = completed;
            case "environment" -> enviroment = completed;
            case "globalPerspec" -> globalPerspec = completed;
            case "techSociety" -> techSociety = completed;
            case "firstYearWriting" -> FirstYearWritingRequirement = completed;
            case "generalWriting" -> GeneralWritingRequirement = completed;
            case "upperDivisionWriting" -> GeneralUpperDivisionWritingRequirement = completed;
            case "upperDivisionWritingInMajor" -> UpperDivisionWritingRequirementWithinMajor = completed;
            default -> throw new IllegalArgumentException("Unknown requirement: " + key);
        }
    }

    public void setCourseElecCredits(int courseElecCredits) {
        if (courseElecCredits < 0) throw new IllegalArgumentException("Elective credits can't be negative");
        this.courseElecCredits = courseElecCredits;
    }
    public int[] getMajCoursesCompleted() {return majCoursesCompleted;}

    //---- Prerequisites ----
    //Prerequisite text for each course, same shape as the course lists ("" = none listed in the catalog)
    public String[][] getReqPrereqs() {
        String[][] reqCourses = major.getReqCourses();
        String[][] result = new String[reqCourses.length][];
        for (int i = 0; i < reqCourses.length; i++) {
            result[i] = java.util.Arrays.stream(reqCourses[i]).map(Prerequisites::of).toArray(String[]::new);
        }
        return result;
    }
    public String[] getMajorPrereqs() {
        return java.util.Arrays.stream(major.getMajorCourses()).map(Prerequisites::of).toArray(String[]::new);
    }
    public int[][] getPrereqsCompleted() {return prereqsCompleted;}
    public int[] getMajPrereqsCompleted() {return majPrereqsCompleted;}
    public void setPrereqsCompleted(int categoryIndex, int courseIndex, boolean completed) {
        if (categoryIndex < 0 || categoryIndex >= prereqsCompleted.length
                || courseIndex < 0 || courseIndex >= prereqsCompleted[categoryIndex].length) {
            throw new IllegalArgumentException("No such course");
        }
        if (Prerequisites.of(major.getReqCourses()[categoryIndex][courseIndex]).isEmpty()) {
            throw new IllegalArgumentException("This course has no prerequisites");
        }
        prereqsCompleted[categoryIndex][courseIndex] = completed ? 1 : 0;
    }
    public void setMajorPrereqsCompleted(int courseIndex, boolean completed) {
        if (courseIndex < 0 || courseIndex >= majPrereqsCompleted.length) {
            throw new IllegalArgumentException("No such course");
        }
        if (Prerequisites.of(major.getMajorCourses()[courseIndex]).isEmpty()) {
            throw new IllegalArgumentException("This course has no prerequisites");
        }
        majPrereqsCompleted[courseIndex] = completed ? 1 : 0;
    }
    //How many courses have prerequisites, and how many of those are checked as done
    public int prereqCoursesTotal() {
        int total = 0;
        for (String[] category : getReqPrereqs()) for (String p : category) if (!p.isEmpty()) total++;
        for (String p : getMajorPrereqs()) if (!p.isEmpty()) total++;
        return total;
    }
    public int prereqCoursesDone() {
        int done = 0;
        String[][] reqPrereqs = getReqPrereqs();
        for (int cat = 0; cat < reqPrereqs.length; cat++)
            for (int i = 0; i < reqPrereqs[cat].length; i++)
                if (!reqPrereqs[cat][i].isEmpty() && prereqsCompleted[cat][i] == 1) done++;
        String[] majorPrereqs = getMajorPrereqs();
        for (int i = 0; i < majorPrereqs.length; i++)
            if (!majorPrereqs[i].isEmpty() && majPrereqsCompleted[i] == 1) done++;
        return done;
    }
    //Makes the prerequisite arrays match the course lists, keeping any boxes already checked.
    //Needed for rows saved before prerequisites existed (columns are null) and if a course list grows.
    private void fitPrereqArrays() {
        String[][] reqCourses = major.getReqCourses();
        int[][] fitted = new int[reqCourses.length][];
        for (int i = 0; i < reqCourses.length; i++) {
            fitted[i] = new int[reqCourses[i].length];
            if (prereqsCompleted != null && i < prereqsCompleted.length) {
                System.arraycopy(prereqsCompleted[i], 0, fitted[i], 0, Math.min(fitted[i].length, prereqsCompleted[i].length));
            }
        }
        prereqsCompleted = fitted;
        int[] fittedMajor = new int[major.getMajorCourses().length];
        if (majPrereqsCompleted != null) {
            System.arraycopy(majPrereqsCompleted, 0, fittedMajor, 0, Math.min(fittedMajor.length, majPrereqsCompleted.length));
        }
        majPrereqsCompleted = fittedMajor;
    }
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
        fitPrereqArrays();
    }

    //The one place supported majors are listed. Add new majors here.
    private static HashMap<String, Major> buildMajorMap() {
        HashMap<String, Major> map = new HashMap<>();
        map.put("Finance", new FinanceMajor());
        map.put("Accounting", new AccountingMajor());
        map.put("Mechanical Engineering", new MechanicalEngineeringMajor());
        map.put("Chemical Engineering", new ChemicalEngineeringMajor());
        map.put("Applied Economics", new AppliedEconomicsMajor());
        return map;
    }

    //Names of the majors the app supports, alphabetically
    public static List<String> supportedMajors() {
        return buildMajorMap().keySet().stream().sorted().toList();
    }

    //The colleges the app knows about, as their college-wide base classes. A college can have no majors yet.
    private static List<Major> colleges() {
        return List.of(new CarlsonMajor(), new CSEMajor(), new CLAMajor(), new CFANSMajor());
    }

    public record CollegeInfo(String name, String fullName, List<String> majors) {}

    //Every college with its supported majors (alphabetical), for the college -> major dropdowns
    public static List<CollegeInfo> supportedColleges() {
        HashMap<String, Major> majors = buildMajorMap();
        return colleges().stream().map(college -> new CollegeInfo(
                college.getCollegeName(), college.getCollegeFullName(),
                majors.entrySet().stream()
                        .filter(e -> e.getValue().getCollegeName().equals(college.getCollegeName()))
                        .map(java.util.Map.Entry::getKey).sorted().toList()))
                .toList();
    }

    //Switch to a different major. Course progress is reset (the course lists are different), and elective
    //credits reset to the new major's requirement. Liberal Education, other classes and transfer credits stay.
    //Total remaining credits goes back up by the checked courses' credits (the service recalculates it).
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
        //prerequisite checkboxes start over too
        prereqsCompleted = null;
        majPrereqsCompleted = null;
        fitPrereqArrays();
    }
}
