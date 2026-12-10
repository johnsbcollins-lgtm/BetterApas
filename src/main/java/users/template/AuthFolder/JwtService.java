package users.template.AuthFolder;

//I am using jjwt 12.6 which is slightly different from jjwt 11 and earlier
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import users.template.UserFolder.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
//used to set expiration date on token
import java.util.Date;
/*
    Notes:
        builder(): entry point to configure/construct JSON Web Token
        header(): Information about how the token is sign.
        type(): Sets type--Here, JWT not something like "at+JWT". Helps with parsing and security
        and(): Tells builder() no more configuring, time to construct
        subject(): Unique identifier for server to indentify the subject without a database look up
        signWith(key): jjwt 12 picks the strongest algorithm the key length allows (32+ bytes -> HS256,
                       48+ -> HS384, 64+ -> HS512). The current dev secret is 57 bytes, so tokens are HS384.
                       The old signWith(key, SignatureAlgorithm) form is deprecated.
        Keys.hmacShaKeyFor(): builds a proper HMAC-SHA key and throws if the secret is shorter than 256 bits.
        compact(): turns token into the format header.payload.signature
        .claim(): don't have right now, but can use later if I need to add roles
        Header & Payload: They are both encoded by the algorithim, but not encrypted. Hackers could change it,
        but they can't change anything important because the header and payload are also a part of the signature,
        which they can't crack/modify
 */
//@Service keeps logic out of database out of controllers/repos
@Service
public class JwtService {
    private static final long EXPIRATION_MS = 24L * 60 * 60 * 1000; // 24 hours

    private final SecretKey secretKey;

    //@Value injects jwt.secret
    public JwtService(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String genToken(User user){
        return Jwts.builder()
                .header()
                    .type("JWT")
                .and()
                .subject(Long.toString(user.getId()))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(secretKey)
                .compact();
    }

    //Returns the user id stored in the token's subject.
    //Throws a JwtException if the signature is invalid or the token has expired.
    public long parseUserId(String token){
        String subject = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return Long.parseLong(subject);
    }
}
//From a high level what the token looks like:
/*
HEADER
{
    "typ": "JWT",
    "alg": "HS256"
}

        +

PAYLOAD
{
    "sub": "user123",
    "iat": 1234567890,
    "exp": 1234571490,
    "role": "admin"
}

        +

SIGNATURE
HMAC-SHA256(
    header + "." + payload,
    key
)
 */
