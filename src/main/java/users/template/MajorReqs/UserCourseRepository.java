package users.template.MajorReqs;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserCourseRepository extends JpaRepository<UserCourse, Long> {
    List<UserCourse> findByRequirementsId(long requirementsId);
    Optional<UserCourse> findByRequirementsIdAndCourseCode(long requirementsId, String courseCode);
}
