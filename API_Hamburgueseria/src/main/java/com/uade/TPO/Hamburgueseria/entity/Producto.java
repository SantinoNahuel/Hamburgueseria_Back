package com.uade.TPO.Hamburgueseria.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "productos")

public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // Ej: "Burga 1 - Doble"
    private String descripcion; // Descripción corta
    @Column(columnDefinition = "TEXT")
    private String fotoUrl; // Foto para mostrar en el frontend

    @Enumerated(EnumType.STRING)
    private CategoriaProducto categoria; // BURGA | BEBIDA


    private Integer precioCents; // Guardar en centavos
    private Integer stock;
    private Boolean activo = true;
}
