package users.template.UserFolder;

//maps java objects to relational databases
import jakarta.persistence.*;

//validates that emails are proper formatting
import jakarta.validation.constraints.Email;

//validates strings have at least one !null character
import jakarta.validation.constraints.NotBlank;
/*
    Notes: @Entity tells persistence provider to map object fields to columns in a relational database table
    must hve @ID, a public/protected no-arg constructor, and not be declared final
            @Table specifies primary table, can also have secondary/tertiary tables declared.
            @Id specifies primary key of an Entity
            @GeneratedValue automatically generates an @Id value. strategy has a default value, but can
    can change it to something like GenerationType.SEQUENCE, which uses a database sequence object to generate primary
    key values. Often paired with SequenceGenerator.
            @SequenceGenerator determines how a value is generated. "name" is the identifier for the specific generator within
    the code, and sequenceName is the name of it in the database. "allocationSize" is how much the value iterates
    per call.
 */
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_seq")
    @SequenceGenerator(name = "user_seq", sequenceName = "user_seq", allocationSize = 1)
    private long id;

    @NotBlank
    @Email(message = "Please enter a valid email address")
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    private String password;

    //maybe merge password and email token later
    private String emailToken;

    protected User() {}

    public User(String email, String password){
        this.email = email;
        this.password = password;
    }
    public long getId(){return id;}
    public String getEmail(){return email;}
    //package-private: only UserService (same package) needs the hash, to check logins
    String getPassword(){return password;}
}
