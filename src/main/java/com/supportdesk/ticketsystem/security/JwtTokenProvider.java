package com.supportdesk.ticketsystem.security;

import com.supportdesk.ticketsystem.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret) {
        byte[] decodedKey = Decoders.BASE64.decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(decodedKey);
    }

    @Value("${jwt.expiration}")
    private long expirationMs;

    public long getExpirationMs() {
        return expirationMs;
    }

    // ---------------------------------------
    // STEP 1: CREATE TOKEN
    // ---------------------------------------
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())                 // Email stored as subject
                .claim("userId", user.getId())              // Custom claim
                .claim("role", user.getRole().name())       // Custom claim
                .setIssuedAt(new Date())                    // Token issue time
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs)) // Expiry
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    // ---------------------------------------
    // STEP 3: VALIDATION METHODS
    // ---------------------------------------

    // Extract email (subject) from token
    public String getEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    // Extract userId from token (our custom claim)
    public Long getUserIdFromToken(String token) {
        try {
            return getClaims(token).get("userId", Long.class);
        } catch (Exception e) {
            return null;
        }
    }

    // Validate if token is expired or invalid
    public boolean isTokenValid(String token) {
        try {
            Date expiration = getClaims(token).getExpiration();
            return expiration.after(new Date()); // true → token valid
        } catch (Exception e) {
            return false; // invalid signature, expired token, etc.
        }
    }

    // Extract all claims
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)   // Validate signature
                .build()
                .parseClaimsJws(token)
                .getBody();                 // Extract payload (claims)
    }
}