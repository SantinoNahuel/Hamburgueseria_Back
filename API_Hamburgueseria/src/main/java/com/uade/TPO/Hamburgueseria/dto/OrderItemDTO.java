package com.uade.TPO.Hamburgueseria.dto;

import lombok.Builder;

@Builder

public record OrderItemDTO(long productId, String productName, String fotoUrl, int quantity, long unitPriceCents,
        long lineTotalCents) {
}
