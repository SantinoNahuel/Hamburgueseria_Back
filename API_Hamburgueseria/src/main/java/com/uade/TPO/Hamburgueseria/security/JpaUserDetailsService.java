package com.uade.TPO.Hamburgueseria.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.uade.TPO.Hamburgueseria.entity.Usuario;
import com.uade.TPO.Hamburgueseria.repository.UsuarioRepository;

/**
 * Carga usuarios por mail (username) desde la DB.
 * Devuelve la propia entidad Usuario, que implementa UserDetails.
 */

@Service
public class JpaUserDetailsService implements UserDetailsService {
    private final UsuarioRepository repo;

    public JpaUserDetailsService(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // username == mail
        Usuario u = repo.findByMail(username)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario: " + username));
        return u; // Usuario ya implementa UserDetails
    }
}
