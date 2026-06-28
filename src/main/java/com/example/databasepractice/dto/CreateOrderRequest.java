package com.example.databasepractice.dto;

import com.example.databasepractice.domain.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotNull Long operatorId,
        String customerName,
        PaymentMethod paymentMethod,
        String remark,
        @Valid @NotEmpty List<OrderLineRequest> items
) {
}
