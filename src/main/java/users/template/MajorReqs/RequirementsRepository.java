package users.template.MajorReqs;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementsRepository extends JpaRepository<Requirements, Long>{
    Requirements getRequirementsById(long id);
    Requirements getRequirementsByUserId(long userId);
}
