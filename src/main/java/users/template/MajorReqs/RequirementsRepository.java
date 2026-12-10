package users.template.MajorReqs;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RequirementsRepository extends JpaRepository<Requirements, Long>{
    Optional<Requirements> getRequirementsById(long id);
    //"UserId" makes Spring Data follow the user relation and match on user.id
    Optional<Requirements> getRequirementsByUserId(long userId);

    //Same lookup, but locks the row until the surrounding transaction ends (see RequirementsService)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Requirements r where r.user.id = :userId")
    Optional<Requirements> lockByUserId(@Param("userId") long userId);
}
