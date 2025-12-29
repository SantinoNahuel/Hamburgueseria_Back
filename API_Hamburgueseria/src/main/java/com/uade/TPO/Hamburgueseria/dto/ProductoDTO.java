package com.uade.TPO.Hamburgueseria.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.uade.TPO.Hamburgueseria.entity.CategoriaProducto;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString

/**
 * DTO para transferir datos de Producto entre backend y frontend.
 * No debe llevar anotaciones de JPA (esas van en la entidad).
 */

public class ProductoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    @JsonProperty("fotoUrl")
    private String fotoUrl; // Foto para mostrar en el frontend

    @Enumerated(EnumType.STRING)
    private CategoriaProducto categoria; // BURGA | BEBIDA

    private Integer precioCents; // Guardar en centavos
    private Integer stock;
    private Boolean activo = true;
}