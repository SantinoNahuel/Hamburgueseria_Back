package com.uade.TPO.Hamburgueseria.service;

import com.uade.TPO.Hamburgueseria.entity.Usuario;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtServiceImpl implements JwtService {

    @Value("${security.jwt.secret:9nZP0g3eK4tV7qY1sB8mR2xF6uH9cL3pD5wJ7zQ1aS8mT4rU}")
    private String secret;

    @Value("${security.jwt.exp-hours:12}")
    private long expHours;

    private Key key() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    // Método viejo (puedes dejarlo si la interfaz lo pide, o borrarlo si ya no se
    // usa)
    @Override
    public String generateToken(Usuario user) {
        return generateToken(user.getMail(), java.util.Collections.emptyList());
    }

    // --- 🔥 ESTE ES EL MÉTODO NUEVO QUE FALTABA ---
    @Override
    public String generateToken(String username, Collection<String> roles) {
        Instant now = Instant.now();

        // Aquí guardamos los roles dentro del token
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);

        return Jwts.builder()
                .setSubject(username)
                .addClaims(claims) // <--- ¡AQUÍ SE INCRUSTAN LOS PERMISOS!
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(expHours, ChronoUnit.HOURS)))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }
    // ----------------------------------------------

    @Override
    public boolean isTokenValid(String token, Usuario user) {
        try {
            String username = extractUsername(token);
            return username.equals(user.getMail()) && !isExpired(token);
        } catch (JwtException e) {
            return false;
        }
    }

    @Override
    public String extractUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    private boolean isExpired(String token) {
        Date exp = Jwts.parserBuilder().setSigningKey(key()).build()
                .parseClaimsJws(token).getBody().getExpiration();
        return exp.before(new Date());
    }

    @Override
    public void validate(String token) throws Exception {
        // Validación simple: si el parseo falla, lanza excepción
        Jwts.parserBuilder().setSigningKey(key()).build().parseClaimsJws(token);
    }
}