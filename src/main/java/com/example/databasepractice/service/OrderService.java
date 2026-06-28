package com.example.databasepractice.service;

import com.example.databasepractice.domain.OrderItemView;
import com.example.databasepractice.domain.OrderStatus;
import com.example.databasepractice.domain.OrderSummary;
import com.example.databasepractice.domain.PaymentMethod;
import com.example.databasepractice.domain.ProductView;
import com.example.databasepractice.dto.CreateOrderRequest;
import com.example.databasepractice.dto.OrderDetailResponse;
import com.example.databasepractice.dto.OrderLineRequest;
import com.example.databasepractice.mapper.InventoryMapper;
import com.example.databasepractice.mapper.OrderMapper;
import com.example.databasepractice.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final InventoryMapper inventoryMapper;

    public OrderService(OrderMapper orderMapper, ProductMapper productMapper, InventoryMapper inventoryMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.inventoryMapper = inventoryMapper;
    }

    public List<OrderSummary> findAll(OrderStatus status, String keyword) {
        return orderMapper.findAll(status, keyword == null ? "" : keyword.trim());
    }

    public OrderDetailResponse detail(Long id) {
        var order = orderMapper.findById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return new OrderDetailResponse(order, orderMapper.findItems(id));
    }

    @Transactional
    public OrderDetailResponse create(CreateOrderRequest request) {
        List<Long> productIds = request.items().stream()
                .map(OrderLineRequest::productId)
                .distinct()
                .toList();
        List<ProductView> products = productMapper.findByIds(productIds);
        Map<Long, ProductView> productMap = products.stream()
                .collect(Collectors.toMap(ProductView::id, Function.identity(), (a, b) -> a, LinkedHashMap::new));
        Map<Long, BigDecimal> priceMap = products.stream()
                .collect(Collectors.toMap(ProductView::id, ProductView::price));
        List<OrderCalculator.Line> lines = request.items().stream()
                .map(item -> new OrderCalculator.Line(item.productId(), item.quantity()))
                .toList();
        BigDecimal total = OrderCalculator.total(priceMap, lines);
        String orderNo = "CF" + ORDER_NO_FORMAT.format(LocalDateTime.now()) + String.format("%03d", System.nanoTime() % 1000);
        String customerName = blankToDefault(request.customerName(), "到店顾客");
        PaymentMethod paymentMethod = request.paymentMethod() == null ? PaymentMethod.WECHAT : request.paymentMethod();
        String remark = blankToDefault(request.remark(), "");

        orderMapper.insertOrder(orderNo, request.operatorId(), customerName, total, paymentMethod, remark);
        Long orderId = orderMapper.lastInsertId();

        for (OrderLineRequest line : request.items()) {
            ProductView product = productMap.get(line.productId());
            if (product == null) {
                throw new IllegalArgumentException("商品不存在: " + line.productId());
            }
            int before = product.stockQuantity();
            int after = InventoryPolicy.afterMovement(before, "OUT", line.quantity());
            productMapper.updateStock(product.id(), after);
            BigDecimal lineAmount = product.price().multiply(BigDecimal.valueOf(line.quantity()));
            orderMapper.insertItem(orderId, product.id(), product.name(), product.price(), line.quantity(), lineAmount);
            inventoryMapper.insertRecord(product.id(), request.operatorId(), com.example.databasepractice.domain.InventoryChangeType.OUT,
                    line.quantity(), before, after, "订单出库 " + orderNo);
        }

        return detail(orderId);
    }

    public OrderDetailResponse updateStatus(Long id, OrderStatus status) {
        if (orderMapper.updateStatus(id, status) == 0) {
            throw new IllegalArgumentException("订单不存在");
        }
        return detail(id);
    }

    private static String blankToDefault(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value.trim();
    }
}
