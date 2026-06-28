package com.example.databasepractice.domain;

import java.time.LocalDateTime;

public record ProductCategory(
        Long id,
        String name,
        String description,
        Integer sortOrder,
        LocalDateTime createdAt
) {
}
