package com.uade.TPO.Hamburgueseria.repository;

import com.uade.TPO.Hamburgueseria.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByMail(String mail); // Se usa para login

    Optional<Usuario> findByMail(String mail);
}
