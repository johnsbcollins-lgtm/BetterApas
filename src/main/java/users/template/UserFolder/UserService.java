package users.template.UserFolder;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
/*
    Notes:
        From my research, enforcing on the backend to only accept HTTPS requests and only sending
        sensitive data like passwords to POST methods should be secure enough.
 */
@Service
public class UserService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder){
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }
    public User getUser(long id) {
        return userRepo.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User Not Found"));
    }

    public ResponseEntity<?> addUser(UserRequest registerRequest){
        User user = new User(registerRequest.email(),
                passwordEncoder.encode(registerRequest.password()));
        userRepo.save(user);
        return ResponseEntity.ok("User Added");
    }
    public ResponseEntity<?> login(UserRequest loginRequest){return null;}
}
