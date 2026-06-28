package com.example.databasepractice.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public final class OrderCalculator {

    private OrderCalculator() {
    }

    public record Line(Long productId, Integer quantity) {
    }

    public static BigDecimal total(Map<Long, BigDecimal> prices, List<Line> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (Line line : lines) {
            if (line.quantity() == null || line.quantity() <= 0) {
                throw new IllegalArgumentException("Order line quantity must be positive");
            }
            BigDecimal price = prices.get(line.productId());
            if (price == null) {
                throw new IllegalArgumentException("Missing product price for product " + line.productId());
            }
            total = total.add(price.multiply(BigDecimal.valueOf(line.quantity())));
        }
        return total;
    }
}
