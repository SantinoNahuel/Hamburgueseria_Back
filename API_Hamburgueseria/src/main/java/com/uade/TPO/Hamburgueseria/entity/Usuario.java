package com.uade.TPO.Hamburgueseria.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// Lombok:
// @Getter y @Setter generan getters/setters automáticamente
// @NoArgsConstructor crea el constructor vacío (necesario para JPA)
// @AllArgsConstructor genera constructor con todos los campos (útil en tests)
// @Builder permite crear objetos con el patrón Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity // Marca esta clase como tabla en la BD
@Table(name = "usuarios")

public class Usuario implements UserDetails {

    @Id // PK en la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // Columna: nombre
    private String apellido; // Columna: apellido

    @Column(unique = true) // Columna única (no se puede repetir)
    private String mail;

    @Column(nullable = false) // almacenar hash BCrypt
    private String contrasenia; // (en producción: hasheada)

    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(jakarta.persistence.EnumType.STRING)
    @CollectionTable(name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "rol")
    private Set<Role> roles; // Puede tener varios roles (USER, ADMIN, etc)

    @Override
    public String getUsername() { // Spring Security usará esto como "principal"
        return mail;
    }

    @Override
    public String getPassword() {
        return contrasenia;
    }

    public java.util.Collection<? extends GrantedAuthority> getAuthorities() {
        // Mapea tus enums a authorities de Spring ("ROLE_ADMIN", "ROLE_USER", etc.)
        return roles.stream()
                .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.name()))
                .collect(Collectors.toSet());
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
