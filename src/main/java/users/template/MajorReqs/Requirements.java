package users.template.MajorReqs;

import users.template.UserFolder.User;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/*
    One row per user: their majors, elective and transfer credits, and Liberal Education ticks.
    Per-course checkboxes are UserCourse rows; course lists come from CourseCatalog.
    Total credits remaining isn't stored: RequirementsService calculates it every time.
 */
@Entity
@Table(name = "requirements")
public class Requirements {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "req_seq")
    @SequenceGenerator(name = "req_seq", sequenceName = "req_seq", allocationSize = 1)
    private long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    //One or more major names from the catalog, all in the same college, in the order picked.
    //RequirementsService checks them before setting them. Stored in the requirements_major table.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "requirements_major", joinColumns = @JoinColumn(name = "requirements_id"))
    @OrderColumn(name = "position")
    @Column(name = "major_name", nullable = false, length = 100)
    private List<String> majorNames = new ArrayList<>();

    //elective credits this user still needs; starts at the major's number, then edited by hand
    @Column(name = "course_elec_credits", nullable = false)
    private int courseElecCredits;

    //Credits from transferring, PSEO/dual enrollment, and AP tests, entered as one number
    @Column(name = "transfer_credits", nullable = false)
    private int transferCredits;
    public static final int DEFAULT_TOTAL_CREDITS = 120;

    //Liberal Education: diversified core (all 7 needed)
    private boolean artsHumanity;
    private boolean bioScienceLab;
    private boolean histPerspective;
    private boolean literature;
    private boolean mathThink;
    private boolean physScienceLab;
    private boolean socialScience;
    //Liberal Education: thematic core (Race, Power & Justice + 3 of the other 4)
    private boolean civLifeEthics;
    private boolean racePowJust;
    private boolean environment;
    private boolean globalPerspec;
    private boolean techSociety;
    //Writing requirements (all 4 needed)
    private boolean firstYearWriting;
    private boolean generalWriting;
    private boolean upperDivisionWriting;
    private boolean upperDivisionWritingMajor;

    //JPA needs a no-arg constructor to create the object when it loads a row
    protected Requirements() {}

    public Requirements(User user, List<String> majorNames, int electiveCredits) {
        this.user = user;
        setMajors(majorNames, electiveCredits);
    }

    public long getId() {return id;}
    public List<String> getMajorNames() {return List.copyOf(majorNames);}
    public int getCourseElecCredits() {return courseElecCredits;}
    public int getTransferCredits() {return transferCredits;}
    public void setTransferCredits(int transferCredits) {
        if (transferCredits < 0) throw new IllegalArgumentException("Transfer credits can't be negative");
        this.transferCredits = transferCredits;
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
                new GenEdItem("environment", "Environment", environment),
                new GenEdItem("globalPerspec", "Global Perspectives", globalPerspec),
                new GenEdItem("techSociety", "Technology and Society", techSociety));
    }
    public List<GenEdItem> getWritingRequirements() {
        return List.of(
                new GenEdItem("firstYearWriting", "First-Year Writing", firstYearWriting),
                new GenEdItem("generalWriting", "Writing Intensive (any level)", generalWriting),
                new GenEdItem("upperDivisionWriting", "Upper-Division Writing Intensive", upperDivisionWriting),
                new GenEdItem("upperDivisionWritingInMajor", "Upper-Division Writing Intensive in Major", upperDivisionWritingMajor));
    }
    public boolean isDiversifiedCoreComplete() {
        return getDiversifiedCore().stream().allMatch(GenEdItem::completed);
    }
    //Thematic core: Race, Power & Justice is required, plus any 3 of the other 4 themes
    public static final int OTHER_THEMES_REQUIRED = 3;
    public boolean isThematicCoreComplete() {
        int others = (civLifeEthics ? 1 : 0) + (environment ? 1 : 0) + (globalPerspec ? 1 : 0) + (techSociety ? 1 : 0);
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
            case "environment" -> environment = completed;
            case "globalPerspec" -> globalPerspec = completed;
            case "techSociety" -> techSociety = completed;
            case "firstYearWriting" -> firstYearWriting = completed;
            case "generalWriting" -> generalWriting = completed;
            case "upperDivisionWriting" -> upperDivisionWriting = completed;
            case "upperDivisionWritingInMajor" -> upperDivisionWritingMajor = completed;
            default -> throw new IllegalArgumentException("Unknown requirement: " + key);
        }
    }

    public void setCourseElecCredits(int courseElecCredits) {
        if (courseElecCredits < 0) throw new IllegalArgumentException("Elective credits can't be negative");
        this.courseElecCredits = courseElecCredits;
    }

    //Set the majors. Course checkboxes are kept (they're saved by course code). Liberal Education, other
    //classes and transfer credits stay. RequirementsService works out the new elective credits.
    public void setMajors(List<String> newMajorNames, int electiveCredits) {
        if (newMajorNames.isEmpty()) throw new IllegalArgumentException("Pick at least one major");
        if (newMajorNames.stream().distinct().count() != newMajorNames.size()) {
            throw new IllegalArgumentException("Each major can only be picked once");
        }
        majorNames.clear();
        majorNames.addAll(newMajorNames);
        setCourseElecCredits(electiveCredits);
    }
}
