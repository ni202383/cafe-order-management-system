package com.example.databasepractice.service;

import com.example.databasepractice.domain.InventoryRecordView;
import com.example.databasepractice.domain.ProductView;
import com.example.databasepractice.dto.CreateInventoryRecordRequest;
import com.example.databasepractice.mapper.InventoryMapper;
import com.example.databasepractice.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final ProductMapper productMapper;
    private final InventoryMapper inventoryMapper;

    public InventoryService(ProductMapper productMapper, InventoryMapper inventoryMapper) {
        this.productMapper = productMapper;
        this.inventoryMapper = inventoryMapper;
    }

    public List<InventoryRecordView> findAll() {
        return inventoryMapper.findAll();
    }

    public List<ProductView> lowStockProducts() {
        return productMapper.findLowStock();
    }

    @Transactional
    public InventoryRecordView create(CreateInventoryRecordRequest request) {
        ProductView product = productMapper.findById(request.productId());
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        int beforeQuantity = product.stockQuantity();
        int afterQuantity = InventoryPolicy.afterMovement(beforeQuantity, request.changeType().name(), request.quantity());
        productMapper.updateStock(product.id(), afterQuantity);
        inventoryMapper.insertRecord(product.id(), request.operatorId(), request.changeType(), request.quantity(),
                beforeQuantity, afterQuantity, request.reason());
        return inventoryMapper.findAll().stream()
                .filter(record -> record.productId().equals(product.id())
                        && record.operatorId().equals(request.operatorId())
                        && record.afterQuantity() == afterQuantity)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("库存记录创建后查询失败"));
    }
}
