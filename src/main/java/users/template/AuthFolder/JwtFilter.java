package users.template.AuthFolder;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

//OncePerRequestFilter guarantees that the filter only executes once per request
//Servlets can sometimes call filters multiple times on the same request if you don't use it
/*
    Notes:
        Servlet: Small Java program that runs on a web server to handle client requests + generate web responses.
        HttpServletRequest / HttpServletResponse: the incoming request and outgoing response.
        FilterChain: Manages the sequence of filters. calls doFilter(request, response) to pass control to next filter.
                     Requests go down the chain of filters, responses go up.
        UsernamePasswordAuthenticationToken: With the three parameter constructor (principal, credentials,
                     authorities) it is marked as authenticated.
        SecurityContextHolder: Stores the current request's authentication. It is thread-local, and
                     setContext() is what actually makes Spring treat the user as logged in.

        This filter does NOT reject requests itself. If there is no token (or a bad one) it just leaves the
        user unauthenticated and lets SecurityConfig decide: public paths go through, protected ones get a 401.

        Not a @Component on purpose: a @Component filter would also be registered as a plain servlet filter and
        run outside Spring Security. SecurityConfig creates it and puts it in the security chain instead.
 */
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    //makes the compiler make sure that my method has the same signature as the one in the parent class/interface
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        //authHeader should take the form Bearer {token}
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            //start at 7 because "Bearer " is 7 characters long
            String token = authHeader.substring(7);
            try {
                long userId = jwtService.parseUserId(token);

                //principal is the user id; no password stored because the token already proved who they are.
                //Empty list = no roles yet.
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userId, null, List.of());

                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authentication);
                SecurityContextHolder.setContext(context);
            } catch (JwtException | IllegalArgumentException e) {
                //invalid/expired token: stay unauthenticated, protected endpoints will return 401
                SecurityContextHolder.clearContext();
            }
        }

        chain.doFilter(request, response);
    }
}
