package users.template.MajorReqs;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class RequirementsService {
    private final RequirementsRepository requirementsRepository;
    private final TakenCourseRepository takenCourseRepository;
    private final UserCourseRepository userCourseRepository;
    private final CourseCatalog catalog;

    public RequirementsService(RequirementsRepository requirementsRepository, TakenCourseRepository takenCourseRepository,
                               UserCourseRepository userCourseRepository, CourseCatalog catalog) {
        this.requirementsRepository = requirementsRepository;
        this.takenCourseRepository = takenCourseRepository;
        this.userCourseRepository = userCourseRepository;
        this.catalog = catalog;
    }

    //---- Reading ----
    @Transactional(readOnly = true)
    public RequirementsView view(long userId) {
        return toView(getRequirementsByUserId(userId));
    }

    //"ECON 1101 Microeconomics" or "econ1101" -> "ECON 1101", so classes entered under "Other classes taken"
    //count toward prerequisites
    private static final Pattern COURSE_CODE = Pattern.compile("^\\s*([A-Za-z]{2,5})\\s*(\\d{4}[A-Za-z]?)\\b");
    static String courseCodeOf(String name) {
        Matcher m = COURSE_CODE.matcher(name);
        return m.find() ? m.group(1).toUpperCase() + " " + m.group(2).toUpperCase() : null;
    }

    //Builds the frontend snapshot. Every number is calculated fresh from the checkboxes.
    private RequirementsView toView(Requirements r) {
        List<RequirementsView.TakenCourseView> taken = takenCourseRepository.findByRequirementsIdOrderByIdAsc(r.getId())
                .stream().map(t -> new RequirementsView.TakenCourseView(t.getId(), t.getName(), t.getCredits())).toList();
        int otherClassCredits = taken.stream().mapToInt(RequirementsView.TakenCourseView::credits).sum();

        List<CourseCatalog.Group> groups = catalog.groupsFor(r.getMajorNames());
        Set<String> visible = groups.stream().flatMap(g -> g.courseCodes().stream())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<String, UserCourse> rows = userCourseRepository.findByRequirementsId(r.getId()).stream()
                .collect(Collectors.toMap(UserCourse::getCourseCode, Function.identity()));

        //Only courses in the current major's lists count (boxes from a previous major stay saved but hidden)
        Set<String> checked = visible.stream().filter(c -> rows.containsKey(c) && rows.get(c).isCompleted())
                .collect(Collectors.toSet());
        //Replacement courses in the Class Substitutes box that aren't in the lists themselves
        Set<String> replacements = replacementCodes(visible);
        replacements.removeAll(visible);
        Set<String> checkedReplacements = replacements.stream().filter(c -> rows.containsKey(c) && rows.get(c).isCompleted())
                .collect(Collectors.toSet());
        //What the user has actually taken: boxes checked, and classes added under "Other classes taken"
        Set<String> takenCodes = new java.util.HashSet<>(checked);
        takenCodes.addAll(checkedReplacements);
        taken.forEach(t -> { String code = courseCodeOf(t.name()); if (code != null) takenCodes.add(code); });
        //Required courses done by substitution: every course of one of their options taken
        Map<String, List<String>> substitutedBy = new java.util.HashMap<>();
        for (String code : visible) {
            catalog.substitutions(code).stream().filter(takenCodes::containsAll).findFirst()
                    .ifPresent(option -> substitutedBy.put(code, option));
        }
        Set<String> completed = new java.util.HashSet<>(takenCodes);
        completed.addAll(substitutedBy.keySet());
        Set<String> manual = rows.values().stream().filter(UserCourse::isPrereqsChecked)
                .map(UserCourse::getCourseCode).collect(Collectors.toSet());
        String collegeCode = catalog.collegeOf(r.getMajorNames());
        PrereqResolver prereqs = PrereqResolver.of(catalog, collegeCode, completed, manual);

        List<RequirementsView.GroupView> groupViews = groups.stream().map(g -> new RequirementsView.GroupView(
                g.name(), g.majorSpecific(), g.courseCodes().stream().map(code -> {
                    CourseCatalog.Course c = catalog.course(code);
                    boolean auto = prereqs.isAuto(code);
                    List<String> by = substitutedBy.get(code);
                    return new RequirementsView.CourseView(code, c.label(), c.credits(),
                            checked.contains(code) || by != null,
                            c.prereqText(), c.hasPrereqs(), prereqs.isManual(code), auto, prereqs.isDone(code),
                            auto ? List.of() : prereqs.stillNeeded(code), by == null ? null : String.join(" + ", by));
                }).toList())).toList();

        List<RequirementsView.SubstitutionView> substitutionViews = visible.stream()
                .filter(code -> !catalog.substitutions(code).isEmpty())
                .map(code -> new RequirementsView.SubstitutionView(code, catalog.course(code).label(),
                        substitutedBy.containsKey(code), catalog.substitutions(code).stream()
                        .map(option -> new RequirementsView.SubstituteOptionView(takenCodes.containsAll(option), option.stream()
                                .map(sub -> {
                                    CourseCatalog.Course c = catalog.course(sub);
                                    return new RequirementsView.ReplacementView(sub, c.label(), c.credits(), takenCodes.contains(sub));
                                }).toList())).toList()))
                .toList();

        //Each course counted once, even if it's in two groups. A course done by substitution counts the
        //replacement courses' credits instead of its own.
        int checkedCredits = checked.stream().filter(code -> !substitutedBy.containsKey(code))
                .mapToInt(code -> catalog.course(code).credits()).sum()
                + checkedReplacements.stream().mapToInt(code -> catalog.course(code).credits()).sum();
        List<String> withPrereqs = visible.stream().filter(code -> catalog.course(code).hasPrereqs()).toList();
        int prereqsDone = (int) withPrereqs.stream().filter(prereqs::isDone).count();
        int remaining = Math.max(0, Requirements.DEFAULT_TOTAL_CREDITS - (checkedCredits + otherClassCredits + r.getTransferCredits()));

        CourseCatalog.College college = catalog.college(collegeCode);
        return new RequirementsView(r.getMajorNames(), college.code(), college.fullName(), groupViews, substitutionViews,
                r.getCourseElecCredits(),
                Requirements.DEFAULT_TOTAL_CREDITS, remaining, checkedCredits, otherClassCredits, r.getTransferCredits(),
                taken, prereqsDone, withPrereqs.size(),
                r.getDiversifiedCore(), r.isDiversifiedCoreComplete(),
                r.getThematicCore(), r.isThematicCoreComplete(), Requirements.OTHER_THEMES_REQUIRED,
                r.getWritingRequirements(), r.isWritingComplete());
    }

    //---- Writing ----
    //Every change goes through here: lock the user's row, apply the change, return the new view.
    //IllegalArgumentException (bad course code, negative number, unknown key) becomes a 400.
    private RequirementsView change(long userId, Consumer<Requirements> change) {
        Requirements requirements = lockRequirementsByUserId(userId);
        try {
            change.accept(requirements);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return toView(requirements);
    }

    //Every course that can replace one of these required courses
    private Set<String> replacementCodes(Set<String> required) {
        return required.stream().flatMap(code -> catalog.substitutions(code).stream().flatMap(List::stream))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    //The user's row for a course in their current major's lists, created on first click
    private UserCourse userCourse(Requirements r, String code) {
        return userCourse(r, code, false);
    }
    //replacementOk: also accept a course from the Class Substitutes box (only its big box can be checked)
    private UserCourse userCourse(Requirements r, String code, boolean replacementOk) {
        Set<String> visible = catalog.groupsFor(r.getMajorNames()).stream().flatMap(g -> g.courseCodes().stream())
                .collect(Collectors.toSet());
        boolean listed = visible.contains(code) || (replacementOk && replacementCodes(visible).contains(code));
        if (!listed) throw new IllegalArgumentException("That course isn't in your major's lists: " + code);
        return userCourseRepository.findByRequirementsIdAndCourseCode(r.getId(), code)
                .orElseGet(() -> userCourseRepository.save(new UserCourse(r, code)));
    }

    //Big box: checking/unchecking lowers/raises total credits remaining by that course's credits.
    //Also the boxes in the Class Substitutes box: checking every course of an option completes the course it replaces.
    @Transactional
    public RequirementsView setCourseCompleted(long userId, String code, boolean completed) {
        return change(userId, r -> userCourse(r, code, true).setCompleted(completed));
    }
    //Small box, by hand. Prerequisites met automatically show as done whatever this says.
    @Transactional
    public RequirementsView setPrereqsChecked(long userId, String code, boolean checked) {
        return change(userId, r -> {
            if (!catalog.course(code).hasPrereqs()) throw new IllegalArgumentException("This course has no prerequisites");
            userCourse(r, code).setPrereqsChecked(checked);
        });
    }
    @Transactional
    public RequirementsView setGenEd(long userId, String key, boolean completed) {
        return change(userId, r -> r.setGenEd(key, completed));
    }
    //Elective credits a new student with these majors starts with: each major's number added up
    public int defaultElectiveCredits(List<String> majorNames) {
        return majorNames.stream().mapToInt(m -> catalog.major(m).orElseThrow().electiveCredits()).sum();
    }

    //Set the user's majors (one or more, same college). Course checkboxes are kept by course code.
    //Elective credits: within the same college, adding or removing a major adds or subtracts that major's
    //number, so a number edited by hand isn't lost; changing college starts over from the new majors' total.
    @Transactional
    public RequirementsView setMajors(long userId, List<String> majorNames) {
        return change(userId, r -> {
            String newCollege = catalog.collegeOf(majorNames);
            int newDefault = defaultElectiveCredits(majorNames);
            int electives = newCollege.equals(catalog.collegeOf(r.getMajorNames()))
                    ? Math.max(0, r.getCourseElecCredits() + newDefault - defaultElectiveCredits(r.getMajorNames()))
                    : newDefault;
            r.setMajors(majorNames, electives);
        });
    }
    //One of the two ways to lower total credits remaining: transfer + PSEO/dual enrollment + AP, as one number
    @Transactional
    public RequirementsView setTransferCredits(long userId, int credits) {
        return change(userId, r -> r.setTransferCredits(credits));
    }
    //Elective credits stay fully manual
    @Transactional
    public RequirementsView setElectiveCredits(long userId, int credits) {
        return change(userId, r -> r.setCourseElecCredits(credits));
    }
    //The other way: add a class taken (name + credits). Deleting it gives the credits back.
    @Transactional
    public RequirementsView addTakenCourse(long userId, String name, int credits) {
        return change(userId, r -> takenCourseRepository.save(new TakenCourse(r, name.trim(), credits)));
    }
    @Transactional
    public RequirementsView deleteTakenCourse(long userId, long takenCourseId) {
        return change(userId, r -> takenCourseRepository.delete(
                takenCourseRepository.findByIdAndRequirementsId(takenCourseId, r.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found"))));
    }

    public Requirements getRequirementsByUserId(long userId) {
        return requirementsRepository.getRequirementsByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No requirements found for this user"));
    }
    //For changes: loads the row with a database write lock (SELECT ... FOR UPDATE) held until the transaction ends.
    //Without it, two saves at the same moment (e.g. ticking two boxes quickly) can both create the same
    //user_course row, or overwrite each other's change.
    //Must be called inside a @Transactional method, or the lock is released immediately.
    private Requirements lockRequirementsByUserId(long userId) {
        return requirementsRepository.lockByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No requirements found for this user"));
    }
}
