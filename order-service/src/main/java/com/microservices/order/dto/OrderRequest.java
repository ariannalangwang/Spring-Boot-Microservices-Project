package com.microservices.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Objects;

public class OrderRequest {
    @NotBlank(message = "SKU code is required")
    private String skuCode;
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    // Default constructor
    public OrderRequest() {
    }

    // All-args constructor
    public OrderRequest(String skuCode, Integer quantity) {
        this.skuCode = skuCode;
        this.quantity = quantity;
    }

    // Getters
    public String getSkuCode() {
        return skuCode;
    }

    public Integer getQuantity() {
        return quantity;
    }

    // Setters
    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderRequest that = (OrderRequest) o;
        return Objects.equals(skuCode, that.skuCode) && 
               Objects.equals(quantity, that.quantity);
    }

    @Override
    public int hashCode() {
        return Objects.hash(skuCode, quantity);
    }

    @Override
    public String toString() {
        return "OrderRequest{" +
                "skuCode='" + skuCode + '\'' +
                ", quantity=" + quantity +
                '}';
    }
} 