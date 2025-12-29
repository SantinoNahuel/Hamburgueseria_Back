package com.uade.TPO.Hamburgueseria.dto;

// Usamos record (Java 17) para un DTO inmutable y conciso
public record MenuCardDTO(
        String slug,
        String name,
        String description,
        String imageUrl,
        long fromPriceCents
) {}
