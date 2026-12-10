package users.template.MajorReqs;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RequirementsService {
    private final RequirementsRepository requirementsRepository;
    public RequirementsService(RequirementsRepository requirementsRepository) {
        this.requirementsRepository = requirementsRepository;
    }

    public Requirements getRequirementsByUserId(long userId) {
        return requirementsRepository.getRequirementsByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No requirements found for this user"));
    }
    //For changes: loads the row with a database write lock (SELECT ... FOR UPDATE) held until the transaction ends.
    //Without it, two saves at the same moment (e.g. ticking two boxes quickly) both load the old row, and the
    //second one to finish writes its copy over the first, silently losing that change.
    //Must be called inside a @Transactional method, or the lock is released immediately.
    private Requirements lockRequirementsByUserId(long userId) {
        return requirementsRepository.lockByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No requirements found for this user"));
    }
    public String[][] getCollegeRequirements(long userID){
        return getRequirementsByUserId(userID).getMajor().getReqCourses();
    }
    public String[] getMajorCourses(long userID){
        return getRequirementsByUserId(userID).getMajor().getMajorCourses();
    }
    public int getReqCategories(long userID){
        return getRequirementsByUserId(userID).getMajor().getReqCategories();
    }
    public int getReqCoursesPerCategory(long userID){
        return getRequirementsByUserId(userID).getMajor().getReqCoursesPerCategory();
    }
    public int getNumMajCourses(long userID){
        return getRequirementsByUserId(userID).getMajor().getNumMajCourses();
    }
    public int getCourseElecCredits(long userID){
        return getRequirementsByUserId(userID).getMajor().getCourseElecCredits();
    }
    public int getRemainingCredits(long userID){
        return getRequirementsByUserId(userID).getRemainingCredits();
    }
    //Subtract credits the user just completed from what they still need
    @Transactional
    public Requirements updateRemainingCredits(long userID, int completedCredits){
        Requirements requirements = lockRequirementsByUserId(userID);
        applyCredits(() -> requirements.setRemainingCredits(requirements.getRemainingCredits() - completedCredits));
        return requirements;
    }
    @Transactional
    public Requirements updateElectiveCredits(long userID, int completedCredits){
        Requirements requirements = lockRequirementsByUserId(userID);
        applyCredits(() -> requirements.setCourseElecCredits(requirements.getCourseElecCredits() - completedCredits));
        return requirements;
    }
    @Transactional
    public Requirements changeMajor(long userID, String newMajor){
        Requirements requirements = lockRequirementsByUserId(userID);
        try {
            requirements.changeMajor(newMajor);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return requirements;
    }

    //Set both counts directly (what the frontend uses)
    @Transactional
    public Requirements setCredits(long userID, int remainingCredits, int electiveCredits){
        Requirements requirements = lockRequirementsByUserId(userID);
        applyCredits(() -> {
            requirements.setRemainingCredits(remainingCredits);
            requirements.setCourseElecCredits(electiveCredits);
        });
        return requirements;
    }
    //turns "can't be negative" into a 400 response instead of a 500
    private void applyCredits(Runnable change) {
        try {
            change.run();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    //@Transactional: the loaded entity is "managed", so changes to it are saved automatically at the end
    @Transactional
    public Requirements setCourseCompleted(long userId, int category, int index, boolean completed) {
        Requirements requirements = lockRequirementsByUserId(userId);
        try {
            requirements.setCourseAsCompleted(category, index, completed);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return requirements;
    }

    @Transactional
    public Requirements setMajorCourseCompleted(long userId, int index, boolean completed) {
        Requirements requirements = lockRequirementsByUserId(userId);
        try {
            requirements.setMajorCourseAsCompleted(index, completed);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return requirements;
    }
}
