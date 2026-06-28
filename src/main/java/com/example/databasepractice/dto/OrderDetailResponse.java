package com.example.databasepractice.dto;

import com.example.databasepractice.domain.OrderItemView;
import com.example.databasepractice.domain.OrderSummary;

import java.util.List;

public record OrderDetailResponse(
        OrderSummary order,
        List<OrderItemView> items
) {
}
