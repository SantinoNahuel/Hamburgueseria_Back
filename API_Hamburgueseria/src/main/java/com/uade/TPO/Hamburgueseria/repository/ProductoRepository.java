package com.uade.TPO.Hamburgueseria.repository;

import java.util.List;

import com.uade.TPO.Hamburgueseria.entity.CategoriaProducto;
import com.uade.TPO.Hamburgueseria.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoria(CategoriaProducto categoria);

    List<Producto> findByNombreAndCategoria(String nombre,
            CategoriaProducto categoria);


    List<Producto> findByNombre(String nombre);
    
    // Reserva stock de manera atómica; devuelve 1 si pudo, 0 si no había stock suficiente
    @Modifying
    @Query("update Producto p set p.stock = p.stock - :qty " +
        "where p.id = :id and p.stock >= :qty")
    int tryReserve(@Param("id") Long id, @Param("qty") int qty);
}
