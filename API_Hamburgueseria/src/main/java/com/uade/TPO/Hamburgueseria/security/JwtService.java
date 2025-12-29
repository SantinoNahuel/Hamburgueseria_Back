package com.uade.TPO.Hamburgueseria.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.*;

public class JwtService {
    private final Key key;
    private final long expMillis;

    public JwtService(@Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.exp-hours:12}") long expHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes()); // firma HMAC
        this.expMillis = expHours * 60 * 60 * 1000L;
    }

    /** Genera un JWT con subject=username y claim "roles" (lista de strings). */
    public String generateToken(String username, Collection<String> roles) {
        var now = Instant.now();
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);

        return Jwts.builder()
                .setSubject(username)
                .addClaims(claims)
                .setIssuedAt(Date.from(now))
                .setExpiration(new Date(now.toEpochMilli() + expMillis))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return parse(token).getBody().getSubject();
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return (List<String>) parse(token).getBody().getOrDefault("roles", List.of());
    }

    public void validate(String token) {
        parse(token); // lanza si está mal o expirado
    }

    private Jws<Claims> parse(String token) {
        return Jwts.parserBuilder() // create parser
                .setSigningKey(key) // clave para verificar firma
                .build() // Preguntar
                .parseClaimsJws(token); // lanza si está mal o expirado
    }
}
