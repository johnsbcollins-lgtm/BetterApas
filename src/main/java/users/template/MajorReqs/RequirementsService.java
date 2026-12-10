package users.template.MajorReqs;

import org.springframework.stereotype.Service;
import users.template.UserFolder.UserService;
import users.template.UserFolder.User;

@Service
public class RequirementsService {
    private final RequirementsRepository requirementsRepository;
    private final UserService userService;
    public RequirementsService(RequirementsRepository requirementsRepository, UserService userService) {
        this.requirementsRepository = requirementsRepository;
        this.userService = userService;
    }
    
    public Requirements getRequirementsByUserId(long userId) {
        User user = userService.getUser(userId);
        return requirementsRepository.getRequirementsByUserId(user.getId());
    }
    public String[][] getCollegeRequirements(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getReqCourses();
    }
    public String[] getMajorCourses(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getMajorCourses();
    }
    public int getReqCategories(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getReqCategories();
    }
    public int getReqCoursesPerCategory(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getReqCoursesPerCategory();
    }
    public int getNumMajCourses(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getNumMajCourses();
    }
    public int getCourseElecCredits(long userID){
        Requirements requirements = getRequirementsByUserId(userID);
        return requirements.getMajor().getCourseElecCredits();
    }
}
