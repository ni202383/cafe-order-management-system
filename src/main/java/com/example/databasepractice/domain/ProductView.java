package com.example.databasepractice.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductView(
        Long id,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        BigDecimal price,
        String imageUrl,
        Integer stockQuantity,
        Integer warningThreshold,
        ProductStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
