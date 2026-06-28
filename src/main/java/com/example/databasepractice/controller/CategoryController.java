package com.example.databasepractice.controller;

import com.example.databasepractice.api.ApiResponse;
import com.example.databasepractice.domain.ProductCategory;
import com.example.databasepractice.mapper.CategoryMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public ApiResponse<List<ProductCategory>> findAll() {
        return ApiResponse.ok(categoryMapper.findAll());
    }
}
