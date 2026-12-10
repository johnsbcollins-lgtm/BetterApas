package users.template.UserFolder;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Body of POST /api/auth/register. The annotations only run when the controller marks the parameter @Valid.
public record UserRequest(
        @NotBlank @Email(message = "Please enter a valid email address") String email,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotBlank(message = "Please pick a major") String major) {}
