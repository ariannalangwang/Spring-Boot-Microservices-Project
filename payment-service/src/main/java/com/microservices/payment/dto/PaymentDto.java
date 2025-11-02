package com.microservices.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDto {
    
    private Long id;
    private String orderId;
    private Long userId;
    private BigDecimal amount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor
    public PaymentDto() {}
    
    // Constructor with fields
    public PaymentDto(Long id, String orderId, Long userId, BigDecimal amount, 
                     LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    // Constructor without id (for creating new payments)
    public PaymentDto(String orderId, Long userId, BigDecimal amount) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "PaymentDto{" +
                "id=" + id +
                ", orderId='" + orderId + '\'' +
                ", userId=" + userId +
                ", amount=" + amount +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PaymentDto paymentDto = (PaymentDto) o;
        
        if (id != null ? !id.equals(paymentDto.id) : paymentDto.id != null) return false;
        if (orderId != null ? !orderId.equals(paymentDto.orderId) : paymentDto.orderId != null) return false;
        if (userId != null ? !userId.equals(paymentDto.userId) : paymentDto.userId != null) return false;
        if (amount != null ? !amount.equals(paymentDto.amount) : paymentDto.amount != null) return false;
        if (createdAt != null ? !createdAt.equals(paymentDto.createdAt) : paymentDto.createdAt != null) return false;
        return updatedAt != null ? updatedAt.equals(paymentDto.updatedAt) : paymentDto.updatedAt == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (orderId != null ? orderId.hashCode() : 0);
        result = 31 * result + (userId != null ? userId.hashCode() : 0);
        result = 31 * result + (amount != null ? amount.hashCode() : 0);
        result = 31 * result + (createdAt != null ? createdAt.hashCode() : 0);
        result = 31 * result + (updatedAt != null ? updatedAt.hashCode() : 0);
        return result;
    }
}
