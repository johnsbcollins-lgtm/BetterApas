package users.template.MajorReqs;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TakenCourseRepository extends JpaRepository<TakenCourse, Long> {
    List<TakenCourse> findByRequirementsIdOrderByIdAsc(long requirementsId);

    //matching on requirements id too means a user can only ever find (and delete) their own classes
    Optional<TakenCourse> findByIdAndRequirementsId(long id, long requirementsId);

    @Query("select coalesce(sum(t.credits), 0) from TakenCourse t where t.requirements.id = :requirementsId")
    long sumCredits(@Param("requirementsId") long requirementsId);
}
