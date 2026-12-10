package users.template.UserFolder;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/*")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService = userService;
    }
    @GetMapping("/get-user")
    public User getUser(@RequestParam long id){
        return userService.getUser(id);
    }
    @PostMapping("/add-user")
    public ResponseEntity<?> addUser(@RequestBody UserRequest userRequest){
        return userService.addUser(userRequest);
    }
}
