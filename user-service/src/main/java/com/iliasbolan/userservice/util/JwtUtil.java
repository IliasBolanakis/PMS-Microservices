package com.iliasbolan.userservice.util;

import com.iliasbolan.userservice.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for handling JSON Web Tokens (JWT).
 * <p>
 * This component is responsible for generating, signing, and validating JWTs used for stateless authentication.
 * It encapsulates the logic for creating tokens with custom claims (like user roles) and verifying incoming tokens.
 * </p>
 */
@Component
public class JwtUtil {

    /**
     * The secret key used to sign the JWTs.
     * <p>
     * In a production environment, this should be stored securely in {@code application.properties}
     * or an environment variable, rather than hardcoded here.
     * </p>
     */
    private static final String SECRET_KEY = "MY_SUPER_SECRET_KEY_FOR_JWT_SIGNING_MUST_BE_LONG";

    /**
     * The validity period of the token in milliseconds.
     * <p>
     * Currently set to 24 hours (86,400,000 ms). After this time, the client must re-authenticate.
     * </p>
     */
    private static final long EXPIRATION_TIME = 86400000;

    /**
     * Generates a signed JWT token for a specific user.
     * <p>
     * The token includes the user's username as the "Subject" and their role as a custom claim.
     * It is signed using the HS256 algorithm and the defined secret key.
     * </p>
     *
     * @param user The {@link User} entity for whom the token is being generated.
     * @return A compact, URL-safe string representing the signed JWT.
     */
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // Different syntax for JJWT 0.9.1
                .compact();
    }

    /**
     * Validates an incoming token and extracts the Username (Subject).
     * <p>
     * This method attempts to parse the token using the secret key. If the signature is invalid
     * or the token has expired, the underlying library will throw an exception (e.g., SignatureException, ExpiredJwtException).
     * </p>
     *
     * @param token The JWT string to validate.
     * @return The username (Subject) extracted from the valid token.
     */
    public String validateTokenAndGetUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Helper method to parse the token and extract all claims (payload).
     * <p>
     * Note: This implementation uses {@code parser()} which is specific to the older JJWT 0.9.1 version
     * syntax used in this project, rather than the newer {@code parserBuilder()}.
     * </p>
     *
     * @param token The JWT string to parse.
     * @return The {@link Claims} object containing the token payload.
     * @throws io.jsonwebtoken.JwtException If the token is invalid, expired, or tampered with.
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}