package users.template.AuthFolder;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import users.template.UserFolder.LoginRequest;
import users.template.UserFolder.User;
import users.template.UserFolder.UserRequest;
import users.template.UserFolder.UserService;

//Public endpoints (see SecurityConfig). Both return a token the frontend sends back as "Authorization: Bearer <token>".
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record AuthResponse(String token, long userId, String email) {}

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody UserRequest request) {
        return toResponse(userService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return toResponse(userService.login(request));
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtService.genToken(user), user.getId(), user.getEmail());
    }
}
