package com.uade.TPO.Hamburgueseria.repository;

import com.uade.TPO.Hamburgueseria.entity.CodigoDescuento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface CodigoDescuentoRepository extends JpaRepository<CodigoDescuento, Long> {
        // busca por el campo 'codigo' de la entidad
    Optional<CodigoDescuento> findByCodigo(String codigo);

    // si querés traer solo la cantidad de usos (sin la entidad completa):
    @Query("select c.cantUsos from CodigoDescuento c where c.codigo = :codigo")
    Optional<Integer> findCantUsosByCodigo(@Param("codigo") String codigo);

    // (opcional) por si necesitás chequear existencia
    boolean existsByCodigo(String codigo);
}

