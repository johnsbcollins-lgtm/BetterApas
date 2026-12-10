package users.template.UserFolder;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import users.template.MajorReqs.Requirements;
import users.template.MajorReqs.RequirementsRepository;
/*
    Notes:
        From my research, enforcing on the backend to only accept HTTPS requests and only sending
        sensitive data like passwords to POST methods should be secure enough.
        ResponseStatusException: Spring turns it into an HTTP error response with that status + message.
        @Transactional on register: the user and their requirements row are saved together, or not at all.
 */
@Service
public class UserService {
    private final UserRepo userRepo;
    private final RequirementsRepository requirementsRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, RequirementsRepository requirementsRepository,
                       PasswordEncoder passwordEncoder){
        this.userRepo = userRepo;
        this.requirementsRepository = requirementsRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User getUser(long id) {
        return userRepo.getUserById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @Transactional
    public User register(UserRequest request){
        String email = request.email().trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with that email already exists");
        }
        User user = userRepo.save(new User(email, passwordEncoder.encode(request.password())));
        try {
            requirementsRepository.save(new Requirements(request.major(), user));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return user;
    }

    public User login(LoginRequest request){
        User user = userRepo.findByEmail(request.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                //same message for "no such user" and "wrong password" so attackers can't probe for emails
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return user;
    }
}
