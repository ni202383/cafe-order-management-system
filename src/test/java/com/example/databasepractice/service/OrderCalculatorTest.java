package com.example.databasepractice.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderCalculatorTest {

    @Test
    void calculatesTotalFromUnitPriceAndQuantity() {
        Map<Long, BigDecimal> prices = Map.of(
                1L, new BigDecimal("28.00"),
                3L, new BigDecimal("32.00"),
                11L, new BigDecimal("33.00")
        );
        List<OrderCalculator.Line> lines = List.of(
                new OrderCalculator.Line(1L, 2),
                new OrderCalculator.Line(3L, 1),
                new OrderCalculator.Line(11L, 1)
        );

        assertThat(OrderCalculator.total(prices, lines)).isEqualByComparingTo("121.00");
    }

    @Test
    void rejectsMissingProductPrice() {
        Map<Long, BigDecimal> prices = Map.of(1L, new BigDecimal("28.00"));
        List<OrderCalculator.Line> lines = List.of(new OrderCalculator.Line(99L, 1));

        assertThatThrownBy(() -> OrderCalculator.total(prices, lines))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    @Test
    void rejectsNonPositiveQuantity() {
        Map<Long, BigDecimal> prices = Map.of(1L, new BigDecimal("28.00"));
        List<OrderCalculator.Line> lines = List.of(new OrderCalculator.Line(1L, 0));

        assertThatThrownBy(() -> OrderCalculator.total(prices, lines))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("quantity");
    }
}
