package com.microservices.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class OrderResponse {
    private String id;
    private String skuCode;
    private BigDecimal price;
    private Integer quantity;
    private Long userId;
    private LocalDateTime orderTime;

    // Default constructor
    public OrderResponse() {
    }

    // All-args constructor
    public OrderResponse(String id, String skuCode, BigDecimal price, Integer quantity, Long userId, LocalDateTime orderTime) {
        this.id = id;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.userId = userId;
        this.orderTime = orderTime;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getSkuCode() {
        return skuCode;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderResponse that = (OrderResponse) o;
        return Objects.equals(id, that.id) && 
               Objects.equals(skuCode, that.skuCode) && 
               Objects.equals(price, that.price) && 
               Objects.equals(quantity, that.quantity) && 
               Objects.equals(userId, that.userId) &&
               Objects.equals(orderTime, that.orderTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, skuCode, price, quantity, userId, orderTime);
    }

    @Override
    public String toString() {
        return "OrderResponse{" +
                "id='" + id + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", userId=" + userId +
                ", orderTime=" + orderTime +
                '}';
    }
} 