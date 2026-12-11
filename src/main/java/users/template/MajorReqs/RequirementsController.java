package users.template.MajorReqs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//All endpoints act on the logged-in user's own requirements (user id comes from the token).
//Every endpoint returns the full RequirementsView so the frontend can redraw with the new numbers.
@RestController
@RequestMapping("/api/requirements")
public class RequirementsController {
    public record MajorsRequest(@NotEmpty(message = "Pick at least one major") List<@NotBlank String> majors) {}
    public record CreditsRequest(@NotNull @Min(0) @Max(300) Integer credits) {}
    public record TakenCourseRequest(@NotBlank @Size(max = 100) String name,
                                     @NotNull @Min(1) @Max(20) Integer credits) {}

    private final RequirementsService requirementsService;

    public RequirementsController(RequirementsService requirementsService) {
        this.requirementsService = requirementsService;
    }

    @GetMapping
    public RequirementsView get(@AuthenticationPrincipal Long userId) {
        return requirementsService.view(userId);
    }

    //Big box: "I've taken this course". Course codes have a space, so it's sent encoded:
    //e.g. PUT /api/requirements/courses/ACCT%205101?completed=true
    @PutMapping("/courses/{code}")
    public RequirementsView setCourse(@AuthenticationPrincipal Long userId, @PathVariable String code,
                                      @RequestParam boolean completed) {
        return requirementsService.setCourseCompleted(userId, code, completed);
    }

    //Small box: "I've done the prerequisites", checked by hand, e.g. PUT /api/requirements/prereqs/ME%203331?completed=true
    @PutMapping("/prereqs/{code}")
    public RequirementsView setPrereqs(@AuthenticationPrincipal Long userId, @PathVariable String code,
                                       @RequestParam boolean completed) {
        return requirementsService.setPrereqsChecked(userId, code, completed);
    }

    //Liberal Education ticks (no credits): diversified core, thematic core, writing.
    //e.g. PUT /api/requirements/gen-ed/racePowJust?completed=true
    @PutMapping("/gen-ed/{key}")
    public RequirementsView setGenEd(@AuthenticationPrincipal Long userId, @PathVariable String key,
                                     @RequestParam boolean completed) {
        return requirementsService.setGenEd(userId, key, completed);
    }

    //Transfer + PSEO/dual enrollment + AP credits, as one number, e.g. {"credits": 15}
    @PutMapping("/transfer-credits")
    public RequirementsView setTransferCredits(@AuthenticationPrincipal Long userId,
                                               @Valid @RequestBody CreditsRequest request) {
        return requirementsService.setTransferCredits(userId, request.credits());
    }

    //Elective credits remaining, set by hand, e.g. {"credits": 6}
    @PutMapping("/elective-credits")
    public RequirementsView setElectiveCredits(@AuthenticationPrincipal Long userId,
                                               @Valid @RequestBody CreditsRequest request) {
        return requirementsService.setElectiveCredits(userId, request.credits());
    }

    //Another class taken, e.g. {"name": "PSY 1001", "credits": 4}
    @PostMapping("/taken-courses")
    public RequirementsView addTakenCourse(@AuthenticationPrincipal Long userId,
                                           @Valid @RequestBody TakenCourseRequest request) {
        return requirementsService.addTakenCourse(userId, request.name(), request.credits());
    }

    @DeleteMapping("/taken-courses/{id}")
    public RequirementsView deleteTakenCourse(@AuthenticationPrincipal Long userId, @PathVariable long id) {
        return requirementsService.deleteTakenCourse(userId, id);
    }

    //Set the logged-in user's majors (one or more, same college), e.g. {"majors": ["Finance", "Accounting"]}.
    //Course checkboxes are kept by course code.
    @PutMapping("/majors")
    public RequirementsView setMajors(@AuthenticationPrincipal Long userId, @Valid @RequestBody MajorsRequest request) {
        return requirementsService.setMajors(userId, request.majors());
    }
}
