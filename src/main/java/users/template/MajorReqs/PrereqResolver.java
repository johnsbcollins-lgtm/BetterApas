package users.template.MajorReqs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/*
    Works out, for one user, whether each course's prerequisites are met.

    A course's prerequisites are DONE when any of these is true:
      - it has no prerequisites at all, or
      - the user checked its "Prerequisites done" box by hand (manual), or
      - they're met AUTOMATICALLY: the course has prerequisite links, and every link group has a course that's
        either completed, or allowed "in the same semester" (concurrent) and itself takeable right now.
    Automatic checks only look at courses. Conditions like "Carlson School student" or "ME upper division"
    stay in the prerequisite text for the user to judge; that's what the manual box is for.

    "Completed" means checked off on the courses page, or added under "Other classes taken" with a name that
    starts with its code (e.g. "ECON 1101 Microeconomics").
 */
public final class PrereqResolver {
    private final Function<String, String> prereqText;              //null = course not in the catalog
    private final Function<String, List<List<CourseCatalog.Link>>> links;
    private final Set<String> completed;
    private final Set<String> manual;

    public PrereqResolver(Function<String, String> prereqText, Function<String, List<List<CourseCatalog.Link>>> links,
                          Set<String> completed, Set<String> manual) {
        this.prereqText = prereqText;
        this.links = links;
        this.completed = completed;
        this.manual = manual;
    }

    public static PrereqResolver of(CourseCatalog catalog, Set<String> completed, Set<String> manual) {
        return new PrereqResolver(code -> {
            CourseCatalog.Course c = catalog.course(code);
            return c == null ? null : c.prereqText();
        }, catalog::prereqLinks, completed, manual);
    }

    public boolean isManual(String code) {
        return manual.contains(code);
    }

    //Met automatically through its links (false when the course has no links to check)
    public boolean isAuto(String code) {
        return isAuto(code, new HashSet<>());
    }

    //The box's checked state: no prerequisites, or checked by hand, or met automatically
    public boolean isDone(String code) {
        return isDone(code, new HashSet<>());
    }

    //Readable unmet link groups, e.g. ["MATH 1372 or MATH 1272", "PHYS 1301W"]; empty if all met or no links
    public List<String> stillNeeded(String code) {
        List<String> needed = new ArrayList<>();
        for (List<CourseCatalog.Link> group : links.apply(code)) {
            if (!groupMet(group, new HashSet<>(Set.of(code)))) {
                needed.add(group.stream()
                        .map(l -> l.requiredCode() + (l.concurrentOk() ? " (can be same semester)" : ""))
                        .collect(Collectors.joining(" or ")));
            }
        }
        return needed;
    }

    private boolean isDone(String code, Set<String> visiting) {
        String text = prereqText.apply(code);
        if (text == null) return false;            //not in the catalog: nothing to judge it by
        if (text.isEmpty()) return true;
        return manual.contains(code) || isAuto(code, visiting);
    }

    private boolean isAuto(String code, Set<String> visiting) {
        List<List<CourseCatalog.Link>> groups = links.apply(code);
        if (groups.isEmpty()) return false;
        //Two courses that must be taken together (CHEM 1071 and its lab CHEM 1065) point at each other.
        //Reaching a course we're already checking means "take them together", which counts as met.
        if (!visiting.add(code)) return true;
        try {
            return groups.stream().allMatch(group -> groupMet(group, visiting));
        } finally {
            visiting.remove(code);
        }
    }

    private boolean groupMet(List<CourseCatalog.Link> group, Set<String> visiting) {
        for (CourseCatalog.Link link : group) {
            if (completed.contains(link.requiredCode())) return true;
            //"can be concurrent": fine if you could take that course this coming semester too
            if (link.concurrentOk()) {
                if (visiting.contains(link.requiredCode())) return true;
                if (isDone(link.requiredCode(), visiting)) return true;
            }
        }
        return false;
    }
}
