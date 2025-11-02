package com.microservices.order.controller;

import com.microservices.order.dto.OrderRequest;
import com.microservices.order.dto.PagedOrderResponse;
import com.microservices.order.dto.OrderResponse;
import com.microservices.order.entity.Order;
import com.microservices.order.mapper.OrderMapper;
import com.microservices.order.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    public OrderController(OrderService orderService, OrderMapper orderMapper) {
        this.orderService = orderService;
        this.orderMapper = orderMapper;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("service", "order-service");
        healthStatus.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(healthStatus);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest orderRequest) {
        // Service automatically extracts user from JWT token
        Order savedOrder = orderService.placeOrder(orderRequest);
        OrderResponse response = orderMapper.toResponse(savedOrder);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<OrderResponse> deleteOrder(@PathVariable String orderId) {
        // Service automatically extracts user from JWT token
        // Fetch order before deletion to return it
        Order order = orderService.getOrderById(orderId);
        OrderResponse response = orderMapper.toResponse(order);

        // Perform deletion
        orderService.deleteOrder(orderId);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PagedOrderResponse> getMyOrders(@RequestParam(name = "pageSize", defaultValue = "20") int pageSize,
                                                          @RequestParam(name = "page", defaultValue = "0") int page) {
        // Service automatically extracts user from JWT token
        Slice<Order> pageSlice = orderService.getOrderByUser(pageSize, page);
        List<OrderResponse> items = pageSlice.getContent().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
        String next = pageSlice.hasNext() ? String.valueOf(page + 1) : null;
        PagedOrderResponse body = new PagedOrderResponse(items, pageSlice.hasNext(), next, pageSize);
        return ResponseEntity.ok(body);
    }
    


    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String orderId) {
        // Service automatically extracts user from JWT token
        Order order = orderService.getOrderById(orderId);
        OrderResponse response = orderMapper.toResponse(order);
        return ResponseEntity.ok(response);
    }

} 