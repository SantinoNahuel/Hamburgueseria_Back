package com.uade.TPO.Hamburgueseria.dto;

import java.util.List;

// DTO para devolver el detalle de una hamburguesa (o combo) con variantes y bebidas
public record ProductDetailResponse(
        String name,             // nombre del producto principal (ej: Burga 1)
        String description,      // descripción larga
        String imageUrl,         // imagen ilustrativa
        List<VariantDTO> variants, // posibles variantes (simple, doble, triple...)
        List<DrinkDTO> drinks      // posibles bebidas asociadas
) {
    // Sub-DTO para variantes de hamburguesa
    public static record VariantDTO(
            Long id,
            long precioCents
    ) {}

    // Sub-DTO para bebidas disponibles
    public static record DrinkDTO(
            Long id,
            String nombre,
            long precioCents
    ) {}
}
