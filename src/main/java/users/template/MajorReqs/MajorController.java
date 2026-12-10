package users.template.MajorReqs;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Public (see SecurityConfig): the register form needs the list before anyone is logged in.
@RestController
@RequestMapping("/api/majors")
public class MajorController {
    @GetMapping
    public List<String> supportedMajors() {
        return Requirements.supportedMajors();
    }
}
