package com.example.databasepractice.controller;

import com.example.databasepractice.api.ApiResponse;
import com.example.databasepractice.domain.OrderStatus;
import com.example.databasepractice.domain.OrderSummary;
import com.example.databasepractice.dto.CreateOrderRequest;
import com.example.databasepractice.dto.OrderDetailResponse;
import com.example.databasepractice.dto.UpdateOrderStatusRequest;
import com.example.databasepractice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<List<OrderSummary>> findAll(@RequestParam(required = false) OrderStatus status,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(orderService.findAll(status, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detail(id));
    }

    @PostMapping
    public ApiResponse<OrderDetailResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok(orderService.create(request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<OrderDetailResponse> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ApiResponse.ok(orderService.updateStatus(id, request.status()));
    }
}
