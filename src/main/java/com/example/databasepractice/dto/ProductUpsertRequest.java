package com.example.databasepractice.dto;

import com.example.databasepractice.domain.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductUpsertRequest(
        @NotNull Long categoryId,
        @NotBlank String name,
        String description,
        @NotNull @DecimalMin("0.00") BigDecimal price,
        String imageUrl,
        @NotNull @Min(0) Integer stockQuantity,
        @NotNull @Min(0) Integer warningThreshold,
        @NotNull ProductStatus status
) {
}
