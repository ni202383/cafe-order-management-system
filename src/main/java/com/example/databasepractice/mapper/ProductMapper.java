package com.example.databasepractice.mapper;

import com.example.databasepractice.domain.ProductStatus;
import com.example.databasepractice.domain.ProductView;
import com.example.databasepractice.dto.ProductUpsertRequest;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("""
            <script>
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, p.price,
                   p.image_url, p.stock_quantity, p.warning_threshold, p.status, p.created_at, p.updated_at
            FROM products p
            JOIN product_categories c ON c.id = p.category_id
            WHERE 1 = 1
            <if test="categoryId != null">
              AND p.category_id = #{categoryId}
            </if>
            <if test="keyword != null and keyword != ''">
              AND (p.name LIKE CONCAT('%', #{keyword}, '%') OR p.description LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="status != null">
              AND p.status = #{status}
            </if>
            ORDER BY c.sort_order, p.id
            </script>
            """)
    List<ProductView> findAll(@Param("categoryId") Long categoryId,
                              @Param("keyword") String keyword,
                              @Param("status") ProductStatus status);

    @Select("""
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, p.price,
                   p.image_url, p.stock_quantity, p.warning_threshold, p.status, p.created_at, p.updated_at
            FROM products p
            JOIN product_categories c ON c.id = p.category_id
            WHERE p.id = #{id}
            """)
    ProductView findById(@Param("id") Long id);

    @Select("""
            <script>
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, p.price,
                   p.image_url, p.stock_quantity, p.warning_threshold, p.status, p.created_at, p.updated_at
            FROM products p
            JOIN product_categories c ON c.id = p.category_id
            WHERE p.id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">
              #{id}
            </foreach>
            </script>
            """)
    List<ProductView> findByIds(@Param("ids") Collection<Long> ids);

    @Select("""
            SELECT p.id, p.category_id, c.name AS category_name, p.name, p.description, p.price,
                   p.image_url, p.stock_quantity, p.warning_threshold, p.status, p.created_at, p.updated_at
            FROM products p
            JOIN product_categories c ON c.id = p.category_id
            WHERE p.stock_quantity <= p.warning_threshold
            ORDER BY p.stock_quantity ASC, p.name ASC
            """)
    List<ProductView> findLowStock();

    @Insert("""
            INSERT INTO products (category_id, name, description, price, image_url, stock_quantity, warning_threshold, status)
            VALUES (#{request.categoryId}, #{request.name}, COALESCE(#{request.description}, ''), #{request.price},
                    COALESCE(#{request.imageUrl}, ''), #{request.stockQuantity}, #{request.warningThreshold}, #{request.status})
            """)
    int insert(@Param("request") ProductUpsertRequest request);

    @Update("""
            UPDATE products
            SET category_id = #{request.categoryId},
                name = #{request.name},
                description = COALESCE(#{request.description}, ''),
                price = #{request.price},
                image_url = COALESCE(#{request.imageUrl}, ''),
                stock_quantity = #{request.stockQuantity},
                warning_threshold = #{request.warningThreshold},
                status = #{request.status}
            WHERE id = #{id}
            """)
    int update(@Param("id") Long id, @Param("request") ProductUpsertRequest request);

    @Update("UPDATE products SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") ProductStatus status);

    @Update("UPDATE products SET stock_quantity = #{afterQuantity} WHERE id = #{id}")
    int updateStock(@Param("id") Long id, @Param("afterQuantity") int afterQuantity);

    @Delete("DELETE FROM products WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
