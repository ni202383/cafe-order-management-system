package com.example.databasepractice.dto;

import com.example.databasepractice.domain.InventoryChangeType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInventoryRecordRequest(
        @NotNull Long productId,
        @NotNull Long operatorId,
        @NotNull InventoryChangeType changeType,
        @NotNull @Min(1) Integer quantity,
        @NotBlank String reason
) {
}
