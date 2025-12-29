package com.uade.TPO.Hamburgueseria.controllers;

import com.uade.TPO.Hamburgueseria.dto.*;
import com.uade.TPO.Hamburgueseria.entity.Role;
import com.uade.TPO.Hamburgueseria.entity.Usuario;
import com.uade.TPO.Hamburgueseria.repository.UsuarioRepository;
import com.uade.TPO.Hamburgueseria.service.AuthenticationService;
import com.uade.TPO.Hamburgueseria.service.UsuarioService;
import com.uade.TPO.Hamburgueseria.service.JwtService;

import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UsuarioController {

    private final AuthenticationService auth;
    private final UsuarioService users;
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    // Registro (hash + token)
    @PermitAll
    @PostMapping("/register")
    public ResponseEntity<UsuarioAuthResponse> register(@RequestBody @Valid UsuarioRegisterRequest req) {
        return ResponseEntity.ok(auth.register(req));
    }

    @PermitAll
    @PostMapping("/seed-admin")
    public ResponseEntity<UsuarioAuthResponse> seedAdmin(@RequestBody @Valid UsuarioRegisterRequest req) {
        if (repo.existsByMail(req.getMail())) {
            // si preferís, cambiá el return type a ResponseEntity<?> para mezclar tipos
            return ResponseEntity.badRequest().build();
        }

        var admin = Usuario.builder()
                .nombre(req.getNombre())
                .apellido(req.getApellido())
                .mail(req.getMail())
                .contrasenia(encoder.encode(req.getContrasenia()))
                .roles(Set.of(Role.ROLE_ADMIN))
                .build();

        repo.save(admin);

        // Generar token directamente para el admin creado
        String token = jwtService.generateToken(admin);

        return ResponseEntity.ok(new UsuarioAuthResponse(token, admin.getNombre(), admin.getMail(), admin.getRoles().toString()));
    }

    // Login (valida credenciales + token)

    @PermitAll
    @PostMapping("/login")
    public ResponseEntity<UsuarioAuthResponse> login(@RequestBody @Valid UsuarioLoginRequest req) {
        return ResponseEntity.ok(auth.login(req));
    }

    // CRUD simples (lecturas)
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(users.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> list() {
        return ResponseEntity.ok(users.list());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        users.delete(id);
        return ResponseEntity.noContent().build(); // 204
    }

    @DeleteMapping("/by-mail/{mail}")
    public ResponseEntity<Void> deleteByMail(@PathVariable String mail) {
        users.deleteByMail(mail);
        return ResponseEntity.noContent().build(); // 204
    }
}
