package users.template.UserFolder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long>{
    Optional<User> getUserById(long id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
