package com.peerskill.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * Utility class for creating and validating JWT tokens.
 *
 * HOW JWT WORKS (for study):
 * A JWT has 3 parts: header.payload.signature
 * - Header: algorithm used (HS256)
 * - Payload (claims): userId, issued-at, expiry
 * - Signature: HMAC-SHA256(header + payload, secret) — prevents tampering
 *
 * When a user logs in:
 *   1. We call generateToken(userId) → returns a JWT string
 *   2. Frontend stores it in localStorage
 *   3. Every subsequent request includes: Authorization: Bearer <token>
 *   4. JwtAuthFilter calls getUserIdFromToken() to identify the caller
 */
@Component
public class JwtUtils {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expirationMs}")
    private long jwtExpirationMs;

    /** Derive a strong SecretKey from the base64-encoded secret property */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generate a signed JWT token embedding the user's ID.
     * Token is valid for `jwtExpirationMs` milliseconds (default: 24 hours).
     */
    public String generateToken(Long userId) {
        return Jwts.builder()
                .subject(String.valueOf(userId))    // userId stored as 'sub' claim
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extract userId from a valid token.
     * Throws JwtException if the token is tampered, expired, or malformed.
     */
    public Long getUserIdFromToken(String token) {
        String subject = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        return Long.parseLong(subject);
    }

    /**
     * Validate that a token is properly signed and not expired.
     * Returns false (not throws) so the filter can handle it gracefully.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
