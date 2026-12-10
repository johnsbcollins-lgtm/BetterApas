package users.template.AuthFolder;

import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.FilterChain;
import java.io.IOException;
import java.util.ArrayList;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.ServletException;
import io.jsonwebtoken.Claims;
import javax.crypto.spec.SecretKeySpec;

//OncePerRequestFilter guarantees that the filter only executes once per request
//Servlets can sometimes call filters multiple times on the same request if you don't use it
//going to add an emailService class later, but for now it's fine.
/*
    Notes:
        Servlet: Small Java program that runs on a web server to handle client requests + generate web responses. Helps
                Makes the web page not have to be a pre-written file; allows for user-specific content, user inputs,
                and real-time updates to the page
        HttpServletRequest: Handles incoming HTTP requests. When a client sends an HTTP request, the underlying servlet
        container instantiates an implementation of this interface and passes it directly to the servlet's life cycle
        or service methods
        HttpServletResponse: Same as request basically
        FilterChain: Manages the sequence of filters. calls doFilter(request, response) to pass control to next filter
                     Requests go down the chain of filters, responses go up. If the filter is the last in the chain,
                     it calls the resource being accessed like a servlet.
        IOException: Handles issues like reading a file, downloading data from the internet, or database communication
                     issues
        ServletException: Tells servlet there was an issue with executing the servlet, allowing it to route
                          a user to a web page defined by whatever your configurations are
        sendError(): sends specified error message. first parameter is an int with the code (like 404 or whatever)
                     Can send an error message as a string parameter if you so choose as well
        SC_UNAUTHORIZED: Static code for 401, saying user needs HTTP auth
        Claims: extends Map<String, Object>, where each String key corresponds to predefined names like subject(sub)
                or issuer(iss)
        parseSignedClaims(): Kind of self explanatory, parses the token. Returns a Jws<Claims> object.
        getPayload(): Gets the Claims part of the Jws object
        UsernamePasswordAuthenticationToken: Creates a new token. With three parameter constructor:
                                             principal(usually username/email), credentials(usually password),
                                             and authorities. isVerified() returns true. 2 parameter one sets
                                             isVerified() returns false.
        SecurityContextHolder: Stores user's authentication status by holding the user's current authentication object
                                in the SecurityContext container.
        createEmptyContext(): Static method from the SecurityContextHolder class that does exactly what it sounds like
                              does
        setAuthentication(): sets the authentication object in the SecurityContext object.
        Note that again, parsing method names is different in JJWT 12+

 */
//Somewhat similar to a class-level bean. Spring automatically handles the lifecycle of this class.
//@Component is needed for spring to automatically call it on servlet responses
@Component
public class JwtFilter extends OncePerRequestFilter {

    //injection of the proper value
    @Value("${jwt.secret}")
    private String secret;

    //makes the compiler make sure that my method has the same signature as the one in the parent class/interface
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException{
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHAS256");
        //this will basically make this method to do nothing, but it is fine for now.
        if (request.getServletPath().startsWith("/*")) {
            chain.doFilter(request, response);
            return;
        }
        //authHeader should take the form Bearer {token}, caps doesn't matter here
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ") ){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing Token");
        }

        //start at 7 because "Bearer " is 7 characters long
        //parseSignedClaims throws error if signature is invalid
        try{
            String token = authHeader.substring(7);
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            //Gets user, doesn't store password because user is already verified, and have that arrayList to store
            //any roles they user might have. None right now, might add some in the future
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            claims.getSubject(), null, new ArrayList<>()
                    );

            //Basically tells spring to treat user as authenticated for the rest of the request
            //Don't use SecurityContextHolder.getContext().setAuthentication(authentication) because of race conditions
            //If users somehow obtain a reference to the same SecurityContext, it would cause a ton of issues
            //Because spring pretty much automatically uses multithreading
            //creating a new context makes it treat it as thread specific no matter what
            //Don't think it would cause a problem here, but it's just best practice
            //actually should never be a problem because spring makes all this context stuff thread-local but whatever
            //it's probably better to do it this way anyway to make it explicit that the current context is different
            //than the old
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            //return control back
            chain.doFilter(request, response);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid Token");
        }
    }
}
