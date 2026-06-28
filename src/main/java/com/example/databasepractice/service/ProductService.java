package com.example.databasepractice.service;

import com.example.databasepractice.domain.ProductStatus;
import com.example.databasepractice.domain.ProductView;
import com.example.databasepractice.dto.ProductUpsertRequest;
import com.example.databasepractice.mapper.ProductMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<ProductView> findAll(Long categoryId, String keyword, ProductStatus status) {
        return productMapper.findAll(categoryId, keyword == null ? "" : keyword.trim(), status);
    }

    public ProductView create(ProductUpsertRequest request) {
        productMapper.insert(request);
        return productMapper.findAll(null, request.name(), null).stream()
                .filter(product -> product.name().equals(request.name()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("商品创建后查询失败"));
    }

    public ProductView update(Long id, ProductUpsertRequest request) {
        if (productMapper.update(id, request) == 0) {
            throw new IllegalArgumentException("商品不存在");
        }
        return productMapper.findById(id);
    }

    public ProductView updateStatus(Long id, ProductStatus status) {
        if (productMapper.updateStatus(id, status) == 0) {
            throw new IllegalArgumentException("商品不存在");
        }
        return productMapper.findById(id);
    }

    public void delete(Long id) {
        if (productMapper.delete(id) == 0) {
            throw new IllegalArgumentException("商品不存在");
        }
    }
}
