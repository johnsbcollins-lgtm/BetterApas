package users.template.UserFolder;

//What the API sends back about a user. Never return the User entity itself: it holds the password hash.
public record UserResponse(long id, String email) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail());
    }
}
