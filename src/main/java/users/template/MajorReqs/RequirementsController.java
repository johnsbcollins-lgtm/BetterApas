package users.template.MajorReqs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
                                       int courseElecCredits, int remainingCredits) {
        static RequirementsResponse from(Requirements r) {
            return new RequirementsResponse(r.getMajorName(),
                    r.getMajorReqCourses(), r.getCoursesCompleted(),
                    r.getMajorCourses(), r.getMajCoursesCompleted(),
                    r.getCourseElecCredits(), r.getRemainingCredits());
        }
    }

    //Body of PUT /api/requirements/credits
    public record CreditsRequest(@NotNull @Min(0) @Max(999) Integer remainingCredits,
                                 @NotNull @Min(0) @Max(999) Integer electiveCredits) {}

    public record MajorRequest(@NotBlank String major) {}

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

    //Manually set the credit counts, e.g. {"remainingCredits": 104, "electiveCredits": 6}
    @PutMapping("/credits")
    public RequirementsResponse setCredits(@AuthenticationPrincipal Long userId, @Valid @RequestBody CreditsRequest request) {
        return RequirementsResponse.from(requirementsService.setCredits(userId,
                request.remainingCredits(), request.electiveCredits()));
    }

    //Switch the logged-in user's major (resets course progress), e.g. {"major": "Finance"}
    @PutMapping("/major")
    public RequirementsResponse changeMajor(@AuthenticationPrincipal Long userId, @Valid @RequestBody MajorRequest request) {
        return RequirementsResponse.from(requirementsService.changeMajor(userId, request.major()));
    }
}
