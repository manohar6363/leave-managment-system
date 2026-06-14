package com.lms.security;

// =============================================
// JwtService.java
// Service for JWT token operations.
// Handles token generation, validation, and claim extraction.
// Uses HMAC-SHA256 signing with a configurable secret key.
// =============================================

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    // Secret key injected from application.properties
    @Value("${jwt.secret}")
    private String secretKey;

    // Token expiration time injected from application.properties (milliseconds)
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    // =============================================
    // Extract username (subject) from the token
    // =============================================
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // =============================================
    // Extract expiration date from the token
    // =============================================
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // =============================================
    // Generic method to extract any claim from the token
    // =============================================
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // =============================================
    // Generate token for a given UserDetails (no extra claims)
    // =============================================
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    // =============================================
    // Generate token with extra claims
    // =============================================
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // =============================================
    // Validate token against UserDetails
    // Checks username match and expiration
    // =============================================
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    // =============================================
    // Check if token is expired
    // =============================================
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // =============================================
    // Parse and return all claims from token
    // =============================================
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // =============================================
    // Decode the base64 secret and create signing key
    // =============================================
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
