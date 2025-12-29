package com.uade.TPO.Hamburgueseria.service;

import com.uade.TPO.Hamburgueseria.dto.*;
import com.uade.TPO.Hamburgueseria.entity.Usuario;
import com.uade.TPO.Hamburgueseria.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority; // Importante
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

        private final UsuarioRepository repository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;

        public UsuarioAuthResponse register(UsuarioRegisterRequest request) {
                if (repository.existsByMail(request.getMail())) {
                        throw new IllegalArgumentException("El mail ya está registrado: " + request.getMail());
                }

                var user = Usuario.builder()
                                .nombre(request.getNombre())
                                .apellido(request.getApellido())
                                .mail(request.getMail())
                                .contrasenia(passwordEncoder.encode(request.getContrasenia()))
                                .roles(Set.of(com.uade.TPO.Hamburgueseria.entity.Role.ROLE_USER))
                                .build();

                repository.save(user);

                // --- CORRECCIÓN: Extraer roles para el token ---
                List<String> roles = user.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList(); // Si da error, usa .collect(Collectors.toList())

                // Pasamos mail y roles explícitamente
                String token = jwtService.generateToken(user.getMail(), roles);

                return UsuarioAuthResponse.builder()
                                .accessToken(token)
                                .nombre(request.getNombre())
                                .mail(request.getMail())
                                .role(user.getRoles().toString())
                                .build();
        }

        public UsuarioAuthResponse login(UsuarioLoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getMail(), request.getContrasenia()));

                var user = repository.findByMail(request.getMail()).orElseThrow();

                // --- CORRECCIÓN CRÍTICA: Extraer roles ---
                // 1. Obtenemos los roles desde user.getAuthorities()
                List<String> roles = user.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList(); // Si usas Java 11 o menos: .collect(Collectors.toList());

                // 2. Generamos el token INCLUYENDO LOS ROLES
                String token = jwtService.generateToken(user.getMail(), roles);

                return UsuarioAuthResponse.builder()
                                .accessToken(token)
                                .nombre(user.getNombre()) // Mejor usar user.getNombre() que request
                                .mail(user.getMail())
                                .role(user.getRoles().toString())
                                .build();
        }
}
