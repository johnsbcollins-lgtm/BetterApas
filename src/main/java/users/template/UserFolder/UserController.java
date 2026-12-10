package users.template.UserFolder;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }

    //@AuthenticationPrincipal = the user id JwtFilter put in the security context.
    //Only lets you read yourself, unlike the old /get-user?id= which let anyone read any user.
    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Long userId){
        return UserResponse.from(userService.getUser(userId));
    }
}
