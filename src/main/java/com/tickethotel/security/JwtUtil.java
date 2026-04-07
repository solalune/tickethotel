package com.tickethotel.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

/**
 * Utilitaire JWT : génère et valide les tokens d'authentification.
 * Un token = une "carte d'identité numérique" envoyée à chaque requête.
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Crée un token JWT pour un utilisateur
    public String generateToken(String email, Long userId, String role, Long hotelId) {
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .claim("role", role)
                .claim("hotelId", hotelId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getKey())
                .compact();
    }

    // Extrait les données du token
    public Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String getEmail(String token)  { return getClaims(token).getSubject(); }
    public Long getUserId(String token)   { return getClaims(token).get("userId", Long.class); }
    public String getRole(String token)   { return getClaims(token).get("role", String.class); }
    public Long getHotelId(String token)  { return getClaims(token).get("hotelId", Long.class); }

    // Vérifie si le token est encore valide
    public boolean isValid(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
}
