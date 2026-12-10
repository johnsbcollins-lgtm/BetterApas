package users.template.MajorReqs;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequirementsRepository extends JpaRepository<Requirements, Long>{
    Optional<Requirements> getRequirementsById(long id);
    //"UserId" makes Spring Data follow the user relation and match on user.id
    Optional<Requirements> getRequirementsByUserId(long userId);
}
