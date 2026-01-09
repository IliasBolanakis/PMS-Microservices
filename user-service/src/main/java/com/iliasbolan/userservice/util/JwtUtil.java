package com.iliasbolan.userservice.util;

import com.iliasbolan.userservice.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    // Ideally store this in application.properties
    private static final String SECRET_KEY = "MY_SUPER_SECRET_KEY_FOR_JWT_SIGNING_MUST_BE_LONG";

    // Token validity: 24 hours (in milliseconds)
    private static final long EXPIRATION_TIME = 86400000;

    /**
     * Generates a JWT token for a specific user.
     */
    public String generateToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // Different syntax for 0.9.1
                .compact();
    }

    /**
     * Validates the token and extracts the Username.
     */
    public String validateTokenAndGetUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Parses the token to extract all claims (payload).
     * FIX: Uses parser() instead of parserBuilder()
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}