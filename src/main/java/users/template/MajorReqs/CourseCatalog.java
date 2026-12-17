package users.template.MajorReqs;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/*
    The course catalog: colleges, majors, courses, requirement groups, prerequisite links and substitutions.
    It's read-only reference data loaded by the Flyway migration V2__course_catalog.sql, so it's read once
    (on first use) and kept in memory. Restart the app after adding a migration that changes it.
    Plain SQL (JdbcTemplate) instead of JPA entities: nothing here is ever written by the app.
 */
@Service
public class CourseCatalog {
    public record College(String code, String fullName) {}
    public record MajorInfo(String name, String collegeCode, int electiveCredits) {}
    //prereqCollege: set when the prerequisite is only "a student in this college" (null otherwise)
    public record Course(String code, String title, int credits, String prereqText, String prereqCollege) {
        //how the course is shown, e.g. "ACCT 5111 – Intermediate Accounting II: 2"
        public String label() { return code + " – " + title + ": " + credits; }
        public boolean hasPrereqs() { return !prereqText.isEmpty(); }
    }
    //A heading with its courses in display order, e.g. "Carlson Required Classes 1".
    //majorSpecific: one major's own courses, or courses shared by several of the user's majors.
    public record Group(String name, boolean majorSpecific, List<String> courseCodes) {}
    //One way to meet one part of a prerequisite. See prereq_link in V1__create_tables.sql.
    public record Link(String requiredCode, boolean concurrentOk) {}
    public record CollegeInfo(String name, String fullName, List<String> majors) {}

    private record Data(List<College> colleges, Map<String, MajorInfo> majors, Map<String, Course> courses,
                        Map<String, List<Group>> collegeGroups, Map<String, List<Group>> majorGroups,
                        Map<String, List<List<Link>>> links, Map<String, List<List<String>>> substitutions) {}

    private final JdbcTemplate jdbc;
    private volatile Data data;

    public CourseCatalog(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    //Loaded on first use rather than at startup, so Flyway has certainly finished creating the tables
    private Data data() {
        Data d = data;
        if (d == null) {
            synchronized (this) {
                if (data == null) data = load();
                d = data;
            }
        }
        return d;
    }

    private Data load() {
        List<College> colleges = jdbc.query("SELECT code, full_name FROM college ORDER BY display_order",
                (rs, i) -> new College(rs.getString("code"), rs.getString("full_name")));

        Map<String, MajorInfo> majors = new LinkedHashMap<>();
        jdbc.query("SELECT name, college_code, elective_credits FROM major ORDER BY name", rs -> {
            majors.put(rs.getString("name"), new MajorInfo(rs.getString("name"), rs.getString("college_code"),
                    rs.getInt("elective_credits")));
        });

        Map<String, Course> courses = new LinkedHashMap<>();
        jdbc.query("SELECT code, title, credits, prereq_text, prereq_college FROM course ORDER BY code", rs -> {
            courses.put(rs.getString("code"), new Course(rs.getString("code"), rs.getString("title"),
                    rs.getInt("credits"), rs.getString("prereq_text"), rs.getString("prereq_college")));
        });

        //groups in position order, each with its courses in position order
        Map<Long, List<String>> groupCourses = new LinkedHashMap<>();
        jdbc.query("SELECT group_id, course_code FROM group_course ORDER BY group_id, position", rs -> {
            groupCourses.computeIfAbsent(rs.getLong("group_id"), k -> new ArrayList<>()).add(rs.getString("course_code"));
        });
        Map<String, List<Group>> collegeGroups = new LinkedHashMap<>();
        Map<String, List<Group>> majorGroups = new LinkedHashMap<>();
        jdbc.query("SELECT id, name, college_code, major_name FROM requirement_group ORDER BY position, id", rs -> {
            List<String> codes = List.copyOf(groupCourses.getOrDefault(rs.getLong("id"), List.of()));
            String college = rs.getString("college_code");
            if (college != null) {
                collegeGroups.computeIfAbsent(college, k -> new ArrayList<>()).add(new Group(rs.getString("name"), false, codes));
            } else {
                majorGroups.computeIfAbsent(rs.getString("major_name"), k -> new ArrayList<>()).add(new Group(rs.getString("name"), true, codes));
            }
        });

        //course -> option groups (AND) -> links (OR)
        Map<String, Map<Integer, List<Link>>> byGroup = new LinkedHashMap<>();
        jdbc.query("SELECT course_code, option_group, required_code, concurrent_ok FROM prereq_link ORDER BY course_code, option_group, id", rs -> {
            byGroup.computeIfAbsent(rs.getString("course_code"), k -> new LinkedHashMap<>())
                    .computeIfAbsent(rs.getInt("option_group"), k -> new ArrayList<>())
                    .add(new Link(rs.getString("required_code"), rs.getBoolean("concurrent_ok")));
        });
        Map<String, List<List<Link>>> links = new LinkedHashMap<>();
        byGroup.forEach((code, groups) -> links.put(code, groups.values().stream().map(List::copyOf).toList()));

        //course -> options (any one) -> replacement courses (all of them)
        Map<String, Map<Integer, List<String>>> subsByOption = new LinkedHashMap<>();
        jdbc.query("SELECT course_code, option_group, replacement_code FROM course_substitution ORDER BY course_code, option_group, id", rs -> {
            subsByOption.computeIfAbsent(rs.getString("course_code"), k -> new LinkedHashMap<>())
                    .computeIfAbsent(rs.getInt("option_group"), k -> new ArrayList<>())
                    .add(rs.getString("replacement_code"));
        });
        Map<String, List<List<String>>> substitutions = new LinkedHashMap<>();
        subsByOption.forEach((code, options) -> substitutions.put(code, options.values().stream().map(List::copyOf).toList()));

        return new Data(List.copyOf(colleges), Map.copyOf(majors), Map.copyOf(courses),
                Map.copyOf(collegeGroups), Map.copyOf(majorGroups), Map.copyOf(links), Map.copyOf(substitutions));
    }

    public Optional<MajorInfo> major(String name) {
        return Optional.ofNullable(name == null ? null : data().majors().get(name));
    }

    //Every group a student in this major sees: the college's groups first, then the major's own
    public List<Group> groupsFor(String majorName) {
        return groupsFor(List.of(majorName));
    }

    //Every group a student with these majors (all in one college) sees, each course listed once:
    //  1. the college's groups, as they are
    //  2. "<A> and <B> Shared Courses": courses two or more of the majors list (one group per set of majors)
    //  3. "<Major> Specific Courses" for each major, with only the courses no other picked major lists
    //A major course that's already in a college group isn't repeated. Empty groups are left out.
    public List<Group> groupsFor(List<String> majorNames) {
        String college = collegeOf(majorNames);
        List<Group> groups = new ArrayList<>(data().collegeGroups().getOrDefault(college, List.of()));
        Set<String> listed = new HashSet<>();
        groups.forEach(g -> listed.addAll(g.courseCodes()));

        //which of the picked majors list each course (majors in the order picked, courses in list order)
        Map<String, List<String>> majorsOfCourse = new LinkedHashMap<>();
        for (String major : majorNames) {
            for (Group g : data().majorGroups().getOrDefault(major, List.of())) {
                for (String code : g.courseCodes()) {
                    if (listed.contains(code)) continue;
                    List<String> majors = majorsOfCourse.computeIfAbsent(code, k -> new ArrayList<>());
                    if (!majors.contains(major)) majors.add(major);
                }
            }
        }

        Map<List<String>, List<String>> shared = new LinkedHashMap<>();
        majorsOfCourse.forEach((code, majors) -> {
            if (majors.size() > 1) shared.computeIfAbsent(majors, k -> new ArrayList<>()).add(code);
        });
        shared.forEach((majors, codes) -> groups.add(new Group(joinNames(majors) + " Shared Courses", true, List.copyOf(codes))));

        for (String major : majorNames) {
            for (Group g : data().majorGroups().getOrDefault(major, List.of())) {
                List<String> own = g.courseCodes().stream()
                        .filter(code -> majorsOfCourse.containsKey(code) && majorsOfCourse.get(code).size() == 1)
                        .toList();
                if (!own.isEmpty()) groups.add(new Group(g.name(), true, own));
            }
        }
        return groups;
    }

    //The one college these majors are all in; refuses unknown majors, none, or majors from different colleges
    public String collegeOf(List<String> majorNames) {
        if (majorNames.isEmpty()) throw new IllegalArgumentException("Pick at least one major");
        Set<String> colleges = new HashSet<>();
        for (String name : majorNames) {
            colleges.add(major(name).orElseThrow(() -> new IllegalArgumentException("Unknown major: " + name)).collegeCode());
        }
        if (colleges.size() > 1) throw new IllegalArgumentException("All your majors have to be in the same college");
        return colleges.iterator().next();
    }

    //["Finance", "Accounting"] -> "Finance and Accounting"; three -> "A, B and C"
    private static String joinNames(List<String> names) {
        if (names.size() == 1) return names.get(0);
        return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }

    public College college(String code) {
        return data().colleges().stream().filter(c -> c.code().equals(code)).findFirst().orElseThrow();
    }

    //null if the course isn't in the catalog (e.g. a prerequisite like MATH 1031 that no major lists)
    public Course course(String code) {
        return data().courses().get(code);
    }

    //A course's prerequisite links: every inner list must be met, by any one of its links. Empty = no links.
    public List<List<Link>> prereqLinks(String code) {
        return data().links().getOrDefault(code, List.of());
    }

    //The ways a course can be replaced: each inner list is one option, met once ALL its courses are completed.
    //Empty = the course can't be substituted. See course_substitution in V7__class_substitutions.sql.
    public List<List<String>> substitutions(String code) {
        return data().substitutions().getOrDefault(code, List.of());
    }

    public List<String> majorNames() {
        return data().majors().keySet().stream().sorted().toList();
    }

    //Every college with its majors (alphabetical), for the college -> major dropdowns. A college can have none.
    public List<CollegeInfo> colleges() {
        return data().colleges().stream().map(c -> new CollegeInfo(c.code(), c.fullName(),
                data().majors().values().stream().filter(m -> m.collegeCode().equals(c.code()))
                        .map(MajorInfo::name).sorted().toList())).toList();
    }
}
