package com.example.databasepractice.domain;

import java.time.LocalDateTime;

public record InventoryRecordView(
        Long id,
        Long productId,
        String productName,
        Long operatorId,
        String operatorName,
        InventoryChangeType changeType,
        Integer quantity,
        Integer beforeQuantity,
        Integer afterQuantity,
        String reason,
        LocalDateTime createdAt
) {
}
