package com.uade.TPO.Hamburgueseria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.uade.TPO.Hamburgueseria.security.JpaUserDetailsService;
import com.uade.TPO.Hamburgueseria.security.JwtAuthFilter;
import com.uade.TPO.Hamburgueseria.service.JwtService;
import org.springframework.security.config.Customizer;

@Configuration
@EnableMethodSecurity(jsr250Enabled = true)
public class SecurityConfig {

    @Bean
    public JwtAuthFilter jwtAuthFilter(JwtService jwt, JpaUserDetailsService uds) {
        return new JwtAuthFilter(jwt, uds);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // USUARIOS
                        .requestMatchers(HttpMethod.POST, "/api/users/login", "/api/users/register").permitAll()
                        .requestMatchers("/api/users/seed-admin").hasAuthority("ROLE_ADMIN")

                        // HERRAMIENTAS
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/h2/**", "/h2-console/**").permitAll()

                        // PRODUCTOS
                        .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasAuthority("ROLE_ADMIN")

                        // CÓDIGOS DE DESCUENTO
                        .requestMatchers(HttpMethod.POST,
                                "/api/codigoDescuento/cantidadUsos",
                                "/api/codigoDescuento/tieneUsos",
                                "/api/codigoDescuento/tieneUso",
                                "/api/codigoDescuento/obtenerValor")
                        .permitAll()
                        .requestMatchers("/api/codigoDescuento/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/cart/agregarCodigoDescuento").permitAll()

                        // PAGOS
                        .requestMatchers("/api/pagos").permitAll()
                        .requestMatchers("/api/pagos/**").permitAll()

                        // ÓRDENES
                        .requestMatchers("/api/orders/confirm").authenticated()
                        .requestMatchers("/api/orders/mine").authenticated()

                        // --- CAMBIO SOLICITADO: ACCESO LIBRE ---
                        .requestMatchers(HttpMethod.GET, "/api/orders").permitAll()
                        // ---------------------------------------

                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        http.headers(h -> h.frameOptions(f -> f.disable()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
