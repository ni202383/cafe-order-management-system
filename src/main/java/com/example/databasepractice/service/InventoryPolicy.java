package com.example.databasepractice.service;

public final class InventoryPolicy {

    private InventoryPolicy() {
    }

    public static boolean isLowStock(int stockQuantity, int warningThreshold) {
        return stockQuantity <= warningThreshold;
    }

    public static int afterMovement(int beforeQuantity, String changeType, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Inventory movement quantity must be positive");
        }
        return switch (changeType) {
            case "IN" -> beforeQuantity + quantity;
            case "OUT" -> {
                if (beforeQuantity < quantity) {
                    throw new IllegalArgumentException("Insufficient stock for outbound movement");
                }
                yield beforeQuantity - quantity;
            }
            case "ADJUST" -> quantity;
            default -> throw new IllegalArgumentException("Unsupported inventory movement type: " + changeType);
        };
    }
}
