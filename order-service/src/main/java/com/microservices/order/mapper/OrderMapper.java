package com.microservices.order.mapper;

import com.microservices.order.dto.OrderRequest;
import com.microservices.order.dto.OrderResponse;
import com.microservices.order.entity.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class OrderMapper {

    public Order toEntity(OrderRequest request) {
        Order order = new Order();
        // Note: orderId is generated automatically in the service layer
        // Note: price is set from product service in the service layer
        // Note: userId is set from JWT token in the service layer
        order.setSkuCode(request.getSkuCode());
        order.setQuantity(request.getQuantity());
        order.setOrderTime(Instant.now());
        return order;
    }

    public OrderResponse toResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setSkuCode(order.getSkuCode());
        response.setPrice(order.getPrice());
        response.setQuantity(order.getQuantity());
        response.setUserId(order.getUserId());
        // Convert Instant to LocalDateTime for API response
        if (order.getOrderTime() != null) {
            response.setOrderTime(LocalDateTime.ofInstant(order.getOrderTime(), ZoneId.systemDefault()));
        }
        return response;
    }
} 