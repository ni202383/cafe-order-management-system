package com.example.databasepractice.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummary(
        Long id,
        String orderNo,
        Long operatorId,
        String operatorName,
        String customerName,
        OrderStatus status,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        String remark,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
