package com.example.databasepractice.mapper;

import com.example.databasepractice.domain.InventoryChangeType;
import com.example.databasepractice.domain.InventoryRecordView;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface InventoryMapper {

    @Insert("""
            INSERT INTO inventory_records
              (product_id, operator_id, change_type, quantity, before_quantity, after_quantity, reason)
            VALUES
              (#{productId}, #{operatorId}, #{changeType}, #{quantity}, #{beforeQuantity}, #{afterQuantity}, #{reason})
            """)
    int insertRecord(@Param("productId") Long productId,
                     @Param("operatorId") Long operatorId,
                     @Param("changeType") InventoryChangeType changeType,
                     @Param("quantity") Integer quantity,
                     @Param("beforeQuantity") Integer beforeQuantity,
                     @Param("afterQuantity") Integer afterQuantity,
                     @Param("reason") String reason);

    @Select("""
            SELECT r.id, r.product_id, p.name AS product_name, r.operator_id, u.display_name AS operator_name,
                   r.change_type, r.quantity, r.before_quantity, r.after_quantity, r.reason, r.created_at
            FROM inventory_records r
            JOIN products p ON p.id = r.product_id
            JOIN users u ON u.id = r.operator_id
            ORDER BY r.created_at DESC, r.id DESC
            """)
    List<InventoryRecordView> findAll();
}
