package com.uade.TPO.Hamburgueseria.dto;
import java.util.List;

public record CreateOrderRequest (List<CreateOrderItem> items, String shippingType, String discountCode, int discountPercent) {

}
