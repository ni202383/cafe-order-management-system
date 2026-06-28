package com.example.databasepractice.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InventoryPolicyTest {

    @Test
    void detectsLowStockWhenCurrentQuantityReachesWarningThreshold() {
        assertThat(InventoryPolicy.isLowStock(3, 4)).isTrue();
        assertThat(InventoryPolicy.isLowStock(4, 4)).isTrue();
        assertThat(InventoryPolicy.isLowStock(5, 4)).isFalse();
    }

    @Test
    void calculatesStockAfterInOutAndAdjustMovements() {
        assertThat(InventoryPolicy.afterMovement(10, "IN", 5)).isEqualTo(15);
        assertThat(InventoryPolicy.afterMovement(10, "OUT", 4)).isEqualTo(6);
        assertThat(InventoryPolicy.afterMovement(10, "ADJUST", 8)).isEqualTo(8);
    }

    @Test
    void rejectsInvalidStockMovement() {
        assertThatThrownBy(() -> InventoryPolicy.afterMovement(3, "OUT", 4))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient");

        assertThatThrownBy(() -> InventoryPolicy.afterMovement(3, "IN", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("quantity");
    }
}
