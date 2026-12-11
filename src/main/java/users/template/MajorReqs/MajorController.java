package users.template.MajorReqs;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Public (see SecurityConfig): the register form needs the list before anyone is logged in.
@RestController
public class MajorController {
    private final CourseCatalog catalog;

    public MajorController(CourseCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/api/majors")
    public List<String> supportedMajors() {
        return catalog.majorNames();
    }

    //Colleges with their majors, e.g. [{"name":"Carlson","fullName":"Carlson School of Management","majors":["Finance"]}, ...]
    @GetMapping("/api/colleges")
    public List<CourseCatalog.CollegeInfo> supportedColleges() {
        return catalog.colleges();
    }
}
