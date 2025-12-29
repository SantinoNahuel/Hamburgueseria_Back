package com.uade.TPO.Hamburgueseria.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.uade.TPO.Hamburgueseria.service.JwtService;

import io.jsonwebtoken.io.IOException;
import org.springframework.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final JpaUserDetailsService uds;

    public JwtAuthFilter(JwtService jwt, JpaUserDetailsService uds) {
        this.jwt = jwt;
        this.uds = uds;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
            jakarta.servlet.http.HttpServletResponse res,
            FilterChain chain) throws ServletException, IOException, java.io.IOException {

        String path = req.getServletPath();

        // Logs para ver qué está pasando
        // System.out.println(">>> Filtro interceptando: " + path);

        if (path.startsWith("/actuator")
                || path.startsWith("/api/pagos")
                || path.startsWith("/h2")) {
            chain.doFilter(req, res);
            return;
        }

        String header = req.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res);
            return;
        }

        String token = header.substring(7);
        try {
            var username = jwt.extractUsername(token);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // Cargamos usuario desde DB
                var userDetails = uds.loadUserByUsername(username);

                // --- 🕵️‍♂️ DEBUG CRÍTICO: MIRA ESTO EN LA CONSOLA ---
                System.out.println("=========================================");
                System.out.println("USUARIO: " + username);
                System.out.println("ROLES CARGADOS DESDE LA DB: " + userDetails.getAuthorities());
                System.out.println("=========================================");
                // ----------------------------------------------------

                // Aquí creamos la autenticación
                var auth = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities() // <--- Aquí es donde Spring lee los permisos
                );

                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        } catch (Exception e) {
            System.out.println(">>> ERROR EN JWT FILTER: " + e.getMessage());
            SecurityContextHolder.clearContext();
        }
        chain.doFilter(req, res);
    }
}