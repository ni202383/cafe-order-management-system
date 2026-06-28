package com.example.databasepractice.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsResponse(
        BigDecimal todayRevenue,
        Integer todayOrders,
        Integer activeProducts,
        Integer lowStockCount,
        List<StatusCount> statusCounts,
        List<TopProduct> topProducts,
        List<CategoryRevenue> categoryRevenue,
        List<SalesTrend> salesTrend
) {

    public record StatusCount(String status, Integer count) {
    }

    public record TopProduct(String productName, Integer quantity, BigDecimal amount) {
    }

    public record CategoryRevenue(String categoryName, BigDecimal amount) {
    }

    public record SalesTrend(String saleDate, Integer orderCount, BigDecimal revenue) {
    }
}
