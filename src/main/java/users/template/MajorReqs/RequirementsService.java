package users.template.MajorReqs;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.function.Consumer;

@Service
public class RequirementsService {
    private final RequirementsRepository requirementsRepository;
    private final TakenCourseRepository takenCourseRepository;
    public RequirementsService(RequirementsRepository requirementsRepository,
                               TakenCourseRepository takenCourseRepository) {
        this.requirementsRepository = requirementsRepository;
        this.takenCourseRepository = takenCourseRepository;
    }

    //---- Reading ----
    public RequirementsView view(long userId) {
        return toView(getRequirementsByUserId(userId));
    }

    //Builds the frontend snapshot. Credit numbers are calculated fresh, never trusted from storage.
    private RequirementsView toView(Requirements r) {
        List<RequirementsView.TakenCourseView> taken = takenCourseRepository.findByRequirementsIdOrderByIdAsc(r.getId())
                .stream().map(t -> new RequirementsView.TakenCourseView(t.getId(), t.getName(), t.getCredits())).toList();
        int otherClassCredits = taken.stream().mapToInt(RequirementsView.TakenCourseView::credits).sum();
        return new RequirementsView(r.getMajorName(),
                r.getMajor().getCollegeName(), r.getMajor().getCollegeFullName(), r.getMajor().getCategoryNames(),
                r.getMajorReqCourses(), r.getCoursesCompleted(),
                r.getMajorCourses(), r.getMajCoursesCompleted(),
                r.getReqPrereqs(), r.getPrereqsCompleted(),
                r.getMajorPrereqs(), r.getMajPrereqsCompleted(),
                r.prereqCoursesDone(), r.prereqCoursesTotal(),
                r.getCourseElecCredits(),
                Requirements.DEFAULT_TOTAL_CREDITS, r.calculateRemainingCredits(otherClassCredits),
                r.checkedCourseCredits(), otherClassCredits, r.getTransferCredits(),
                taken,
                r.getDiversifiedCore(), r.isDiversifiedCoreComplete(),
                r.getThematicCore(), r.isThematicCoreComplete(), Requirements.OTHER_THEMES_REQUIRED,
                r.getWritingRequirements(), r.isWritingComplete());
    }

    //---- Writing ----
    //Every change goes through here: lock the row, apply the change, recalculate remaining credits, return the view.
    //IllegalArgumentException from the entity (bad index, negative number, unknown key) becomes a 400.
    private RequirementsView change(long userId, Consumer<Requirements> change) {
        Requirements requirements = lockRequirementsByUserId(userId);
        try {
            change.accept(requirements);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        requirements.recalculateRemainingCredits((int) takenCourseRepository.sumCredits(requirements.getId()));
        return toView(requirements);
    }

    @Transactional
    public RequirementsView setCourseCompleted(long userId, int category, int index, boolean completed) {
        return change(userId, r -> r.setCourseAsCompleted(category, index, completed));
    }
    @Transactional
    public RequirementsView setMajorCourseCompleted(long userId, int index, boolean completed) {
        return change(userId, r -> r.setMajorCourseAsCompleted(index, completed));
    }
    //"I've done the prerequisites" boxes; they don't change any credit numbers
    @Transactional
    public RequirementsView setPrereqsCompleted(long userId, int category, int index, boolean completed) {
        return change(userId, r -> r.setPrereqsCompleted(category, index, completed));
    }
    @Transactional
    public RequirementsView setMajorPrereqsCompleted(long userId, int index, boolean completed) {
        return change(userId, r -> r.setMajorPrereqsCompleted(index, completed));
    }
    @Transactional
    public RequirementsView setGenEd(long userId, String key, boolean completed) {
        return change(userId, r -> r.setGenEd(key, completed));
    }
    @Transactional
    public RequirementsView changeMajor(long userId, String newMajor) {
        return change(userId, r -> r.changeMajor(newMajor));
    }
    //One of the two ways to lower total credits remaining: transfer + PSEO/dual enrollment + AP, as one number
    @Transactional
    public RequirementsView setTransferCredits(long userId, int credits) {
        return change(userId, r -> r.setTransferCredits(credits));
    }
    //Elective credits stay fully manual
    @Transactional
    public RequirementsView setElectiveCredits(long userId, int credits) {
        return change(userId, r -> r.setCourseElecCredits(credits));
    }
    //The other way: add a class taken (name + credits). Deleting it gives the credits back.
    @Transactional
    public RequirementsView addTakenCourse(long userId, String name, int credits) {
        return change(userId, r -> takenCourseRepository.save(new TakenCourse(r, name.trim(), credits)));
    }
    @Transactional
    public RequirementsView deleteTakenCourse(long userId, long takenCourseId) {
        return change(userId, r -> takenCourseRepository.delete(
                takenCourseRepository.findByIdAndRequirementsId(takenCourseId, r.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found"))));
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
    //Subtract elective credits the user just completed (elective credits are manual; not called by the frontend)
    @Transactional
    public RequirementsView updateElectiveCredits(long userID, int completedCredits){
        return change(userID, r -> r.setCourseElecCredits(r.getCourseElecCredits() - completedCredits));
    }
}
