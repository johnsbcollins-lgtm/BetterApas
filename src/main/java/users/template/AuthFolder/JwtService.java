package users.template.AuthFolder;

//I am using jjwt 12.6 which is slightly different from jjwt 11 and earlier
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import users.template.UserFolder.User;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


import javax.crypto.spec.SecretKeySpec;

//used to set expiration date on token
import java.util.Date;
/*
    Notes:
        builder(): entry point to configure/construct JSON Web Token
        header(): Information about how the token is sign.
        type(): Sets type--Here, JWT not something like "at+JWT". Helps with parsing and security
        and(): Tells builder() no more configuring, time to construct
        subject(): Unique identifier for server to indentify the subject without a database look up
        signWith(key, algo):
        compact(): turns token into the format header.payload.signature http:/properAddress + header.payload.signature
        can be sent to wherever it needs to go by whatever method needs it
        .claim(): don't have right now, but can use later if I need to add roles
        Header & Payload: They are both encoded by the algorithim, but not encrypted. Hackers could change it,
        but they can't change anything important because the header and payload are also a part of the signature,
        which they can't crack/modify
 */
//@Service keeps logic out of database out of controllers/repos
@Service
public class JwtService {
    //@value injects jwt.secret
    @Value("${jwt.secret}")
    private String secret;
    public String genToken(User user){
        SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(), "HmacSHAS256");
        return Jwts.builder()
                .header()
                    .type("JWT")
                .and()
                .subject(Long.toString(user.getId()))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000 * 24) )
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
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