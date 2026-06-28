package com.example.databasepractice.mapper;

import com.example.databasepractice.dto.DashboardStatsResponse.CategoryRevenue;
import com.example.databasepractice.dto.DashboardStatsResponse.SalesTrend;
import com.example.databasepractice.dto.DashboardStatsResponse.StatusCount;
import com.example.databasepractice.dto.DashboardStatsResponse.TopProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface StatsMapper {

    @Select("""
            SELECT COALESCE(SUM(total_amount), 0)
            FROM orders
            WHERE DATE(created_at) = CURRENT_DATE() AND status <> 'CANCELLED'
            """)
    BigDecimal todayRevenue();

    @Select("""
            SELECT COUNT(*)
            FROM orders
            WHERE DATE(created_at) = CURRENT_DATE() AND status <> 'CANCELLED'
            """)
    Integer todayOrders();

    @Select("SELECT COUNT(*) FROM products WHERE status = 'ON_SALE'")
    Integer activeProducts();

    @Select("SELECT COUNT(*) FROM products WHERE stock_quantity <= warning_threshold")
    Integer lowStockCount();

    @Select("""
            SELECT status, COUNT(*) AS count
            FROM orders
            GROUP BY status
            ORDER BY FIELD(status, 'PAID', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED')
            """)
    List<StatusCount> statusCounts();

    @Select("""
            SELECT oi.product_name, SUM(oi.quantity) AS quantity, SUM(oi.line_amount) AS amount
            FROM order_items oi
            JOIN orders o ON o.id = oi.order_id
            WHERE o.status <> 'CANCELLED'
            GROUP BY oi.product_name
            ORDER BY quantity DESC, amount DESC
            LIMIT 6
            """)
    List<TopProduct> topProducts();

    @Select("""
            SELECT c.name AS category_name, COALESCE(SUM(oi.line_amount), 0) AS amount
            FROM product_categories c
            JOIN products p ON p.category_id = c.id
            LEFT JOIN order_items oi ON oi.product_id = p.id
            LEFT JOIN orders o ON o.id = oi.order_id AND o.status <> 'CANCELLED'
            GROUP BY c.id, c.name, c.sort_order
            ORDER BY c.sort_order
            """)
    List<CategoryRevenue> categoryRevenue();

    @Select("""
            SELECT DATE_FORMAT(o.created_at, '%Y-%m-%d') AS sale_date,
                   COUNT(*) AS order_count,
                   COALESCE(SUM(o.total_amount), 0) AS revenue
            FROM orders o
            WHERE o.status <> 'CANCELLED'
            GROUP BY DATE_FORMAT(o.created_at, '%Y-%m-%d')
            ORDER BY sale_date
            """)
    List<SalesTrend> salesTrend();
}
