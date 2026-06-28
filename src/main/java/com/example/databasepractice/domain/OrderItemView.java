package com.example.databasepractice.domain;

import java.math.BigDecimal;

public record OrderItemView(
        Long id,
        Long orderId,
        Long productId,
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineAmount
) {
}
