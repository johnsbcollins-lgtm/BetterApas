package users.template.MajorReqs;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Public (see SecurityConfig): the register form needs the list before anyone is logged in.
@RestController
public class MajorController {
    @GetMapping("/api/majors")
    public List<String> supportedMajors() {
        return Requirements.supportedMajors();
    }

    //Colleges with their majors, e.g. [{"name":"Carlson","fullName":"Carlson School of Management","majors":["Finance"]}, ...]
    @GetMapping("/api/colleges")
    public List<Requirements.CollegeInfo> supportedColleges() {
        return Requirements.supportedColleges();
    }
}
