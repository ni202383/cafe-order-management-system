package com.example.databasepractice.controller;

import com.example.databasepractice.api.ApiResponse;
import com.example.databasepractice.domain.InventoryRecordView;
import com.example.databasepractice.domain.ProductView;
import com.example.databasepractice.dto.CreateInventoryRecordRequest;
import com.example.databasepractice.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/records")
    public ApiResponse<List<InventoryRecordView>> records() {
        return ApiResponse.ok(inventoryService.findAll());
    }

    @GetMapping("/warnings")
    public ApiResponse<List<ProductView>> warnings() {
        return ApiResponse.ok(inventoryService.lowStockProducts());
    }

    @PostMapping("/records")
    public ApiResponse<InventoryRecordView> create(@Valid @RequestBody CreateInventoryRecordRequest request) {
        return ApiResponse.ok(inventoryService.create(request));
    }
}
