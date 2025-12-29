package com.uade.TPO.Hamburgueseria.repository;

import com.uade.TPO.Hamburgueseria.entity.Orden;
import com.uade.TPO.Hamburgueseria.entity.Usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface OrdenRepository extends JpaRepository<Orden, Long> {
    Optional<Orden> findByIdempotencyKey(String idempotencyKey);

    List<Orden> findByUsuarioIdOrderByCreatedAtDesc(Long usuarioId);

    List<Orden> findTop10ByOrderByCreatedAtDesc(); // Método para obtener las últimas 10 órdenes
}
