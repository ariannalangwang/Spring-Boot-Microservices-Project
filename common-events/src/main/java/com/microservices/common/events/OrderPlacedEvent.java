package com.microservices.common.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class OrderPlacedEvent {
    private String orderId;
    private String skuCode;
    private BigDecimal price;
    private Integer quantity;
    private LocalDateTime orderDate;
    private Long userId;

    // Default constructor
    public OrderPlacedEvent() {
    }

    // All-args constructor including userId
    public OrderPlacedEvent(String orderId, String skuCode, BigDecimal price, Integer quantity, LocalDateTime orderDate, Long userId) {
        this.orderId = orderId;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.orderDate = orderDate;
        this.userId = userId;
    }

    // Getters
    public String getOrderId() {
        return orderId;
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

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public Long getUserId() {
        return userId;
    }

    // Setters
    public void setOrderId(String orderId) {
        this.orderId = orderId;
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

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderPlacedEvent that = (OrderPlacedEvent) o;
        return Objects.equals(orderId, that.orderId) && 
               Objects.equals(skuCode, that.skuCode) && 
               Objects.equals(price, that.price) && 
               Objects.equals(quantity, that.quantity) && 
               Objects.equals(orderDate, that.orderDate) &&
               Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, skuCode, price, quantity, orderDate, userId);
    }

    @Override
    public String toString() {
        return "OrderPlacedEvent{" +
                "orderId='" + orderId + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", orderDate=" + orderDate +
                ", userId=" + userId +
                '}';
    }
}
