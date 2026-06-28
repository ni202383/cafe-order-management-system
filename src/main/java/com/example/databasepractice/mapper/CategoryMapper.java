package com.example.databasepractice.mapper;

import com.example.databasepractice.domain.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("""
            SELECT id, name, description, sort_order, created_at
            FROM product_categories
            ORDER BY sort_order, id
            """)
    List<ProductCategory> findAll();
}
