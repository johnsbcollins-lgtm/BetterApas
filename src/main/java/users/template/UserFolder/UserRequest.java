package users.template.UserFolder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

//Body of POST /api/auth/register. The annotations only run when the controller marks the parameter @Valid.
public record UserRequest(
        @NotBlank @Email(message = "Please enter a valid email address") String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        //one or more majors, all in the same college
        @NotEmpty(message = "Please pick a major") List<@NotBlank String> majors) {}
