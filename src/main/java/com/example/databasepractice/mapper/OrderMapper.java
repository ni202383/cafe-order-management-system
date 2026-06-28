package com.example.databasepractice.mapper;

import com.example.databasepractice.domain.OrderItemView;
import com.example.databasepractice.domain.OrderStatus;
import com.example.databasepractice.domain.OrderSummary;
import com.example.databasepractice.domain.PaymentMethod;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderMapper {

    @Insert("""
            INSERT INTO orders (order_no, operator_id, customer_name, status, total_amount, payment_method, remark)
            VALUES (#{orderNo}, #{operatorId}, #{customerName}, 'PAID', #{totalAmount}, #{paymentMethod}, #{remark})
            """)
    int insertOrder(@Param("orderNo") String orderNo,
                    @Param("operatorId") Long operatorId,
                    @Param("customerName") String customerName,
                    @Param("totalAmount") BigDecimal totalAmount,
                    @Param("paymentMethod") PaymentMethod paymentMethod,
                    @Param("remark") String remark);

    @Select("SELECT LAST_INSERT_ID()")
    Long lastInsertId();

    @Insert("""
            INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity, line_amount)
            VALUES (#{orderId}, #{productId}, #{productName}, #{unitPrice}, #{quantity}, #{lineAmount})
            """)
    int insertItem(@Param("orderId") Long orderId,
                   @Param("productId") Long productId,
                   @Param("productName") String productName,
                   @Param("unitPrice") BigDecimal unitPrice,
                   @Param("quantity") Integer quantity,
                   @Param("lineAmount") BigDecimal lineAmount);

    @Select("""
            <script>
            SELECT o.id, o.order_no, o.operator_id, u.display_name AS operator_name, o.customer_name,
                   o.status, o.total_amount, o.payment_method, o.remark, o.created_at, o.updated_at
            FROM orders o
            JOIN users u ON u.id = o.operator_id
            WHERE 1 = 1
            <if test="status != null">
              AND o.status = #{status}
            </if>
            <if test="keyword != null and keyword != ''">
              AND (o.order_no LIKE CONCAT('%', #{keyword}, '%') OR o.customer_name LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY o.created_at DESC, o.id DESC
            </script>
            """)
    List<OrderSummary> findAll(@Param("status") OrderStatus status, @Param("keyword") String keyword);

    @Select("""
            SELECT o.id, o.order_no, o.operator_id, u.display_name AS operator_name, o.customer_name,
                   o.status, o.total_amount, o.payment_method, o.remark, o.created_at, o.updated_at
            FROM orders o
            JOIN users u ON u.id = o.operator_id
            WHERE o.id = #{id}
            """)
    OrderSummary findById(@Param("id") Long id);

    @Select("""
            SELECT id, order_id, product_id, product_name, unit_price, quantity, line_amount
            FROM order_items
            WHERE order_id = #{orderId}
            ORDER BY id
            """)
    List<OrderItemView> findItems(@Param("orderId") Long orderId);

    @Update("UPDATE orders SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") OrderStatus status);
}
