package com.EduTrack.Classroom.StudentManagementSystem.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil
{
    // Injected from application.properties
    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration}")
    private long expiration; // in milliseconds → 86400000 = 24 hours

    // ---------------------------------------------------------------
    // Build the signing key from the Base64-encoded secret
    // ---------------------------------------------------------------
    private SecretKey getSigningKey()
    {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes); // HMAC-SHA256 key
    }

    // ---------------------------------------------------------------
    // GENERATE — called after successful login
    // Creates a signed JWT with the username as the subject
    // ---------------------------------------------------------------
    public String generateToken(String username)
    {
        return Jwts.builder()
                .subject(username)                                          // who the token is for
                .issuedAt(new Date())                                       // when it was created
                .expiration(new Date(System.currentTimeMillis() + expiration)) // when it expires
                .signWith(getSigningKey())                                  // sign with secret
                .compact();                                                 // build the string
    }

    // ---------------------------------------------------------------
    // EXTRACT — pull the username out of a token
    // Called by JwtAuthFilter on every incoming request
    // ---------------------------------------------------------------
    public String extractUsername(String token)
    {
        return Jwts.parser()
                .verifyWith(getSigningKey())   // use same key to verify signature
                .build()
                .parseSignedClaims(token)      // parse and verify
                .getPayload()
                .getSubject();                 // return the username (subject field)
    }

    // ---------------------------------------------------------------
    // VALIDATE — is this token valid for this user?
    // Checks: username matches + token is not expired
    // ---------------------------------------------------------------
    public boolean isTokenValid(String token, UserDetails userDetails)
    {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // ---------------------------------------------------------------
    // Helper — check if token has passed its expiration date
    // ---------------------------------------------------------------
    private boolean isTokenExpired(String token)
    {
        Date expirationDate = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();

        return expirationDate.before(new Date()); // true if expired
    }
}
