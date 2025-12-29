package com.uade.TPO.Hamburgueseria.dto;

import java.util.List;

public record OrderDTO(
        Long id,
        String status,
        String shippingtype,
        long subtotalCents,
        Integer discountPercent,
        long discountCents,
        long shippingCents,
        long totalCents,
        String discountCode,
        String createdAt,
        List<OrderItemDTO> items,
        String userMail // <--- ¡CAMPO NUEVO AGREGADO!
) {
}
