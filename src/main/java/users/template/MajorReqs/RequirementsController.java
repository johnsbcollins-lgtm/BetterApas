package users.template.MajorReqs;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

//All endpoints act on the logged-in user's own requirements (user id comes from the token).
@RestController
@RequestMapping("/api/requirements")
public class RequirementsController {
    //A plain snapshot for the frontend, instead of exposing the entity (which links to User)
    public record RequirementsResponse(String majorName,
                                       String[][] reqCourses, int[][] coursesCompleted,
                                       String[] majorCourses, int[] majCoursesCompleted,
                                       int courseElecCredits) {
        static RequirementsResponse from(Requirements r) {
            return new RequirementsResponse(r.getMajorName(),
                    r.getMajorReqCourses(), r.getCoursesCompleted(),
                    r.getMajorCourses(), r.getMajCoursesCompleted(),
                    r.getCourseElecCredits());
        }
    }

    private final RequirementsService requirementsService;

    public RequirementsController(RequirementsService requirementsService) {
        this.requirementsService = requirementsService;
    }

    @GetMapping
    public RequirementsResponse get(@AuthenticationPrincipal Long userId) {
        return RequirementsResponse.from(requirementsService.getRequirementsByUserId(userId));
    }

    //e.g. PUT /api/requirements/courses/0/2?completed=true
    @PutMapping("/courses/{category}/{index}")
    public RequirementsResponse setCourse(@AuthenticationPrincipal Long userId, @PathVariable int category,
                                          @PathVariable int index, @RequestParam boolean completed) {
        return RequirementsResponse.from(requirementsService.setCourseCompleted(userId, category, index, completed));
    }

    @PutMapping("/major-courses/{index}")
    public RequirementsResponse setMajorCourse(@AuthenticationPrincipal Long userId, @PathVariable int index,
                                               @RequestParam boolean completed) {
        return RequirementsResponse.from(requirementsService.setMajorCourseCompleted(userId, index, completed));
    }
}
