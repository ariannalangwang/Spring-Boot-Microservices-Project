package com.microservices.order.dto;

import java.time.LocalDateTime;
import java.util.Objects;

public class ProductAvailabilityResponse {
    private String skuCode;
    private Integer requiredQuantity;
    private Boolean available;
    private LocalDateTime timestamp;

    // Default constructor
    public ProductAvailabilityResponse() {
    }

    // All-args constructor
    public ProductAvailabilityResponse(String skuCode, Integer requiredQuantity, Boolean available, LocalDateTime timestamp) {
        this.skuCode = skuCode;
        this.requiredQuantity = requiredQuantity;
        this.available = available;
        this.timestamp = timestamp;
    }

    // Getters
    public String getSkuCode() {
        return skuCode;
    }

    public Integer getRequiredQuantity() {
        return requiredQuantity;
    }

    public Boolean getAvailable() {
        return available;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setSkuCode(String skuCode) {
        this.skuCode = skuCode;
    }

    public void setRequiredQuantity(Integer requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductAvailabilityResponse that = (ProductAvailabilityResponse) o;
        return Objects.equals(skuCode, that.skuCode) && 
               Objects.equals(requiredQuantity, that.requiredQuantity) && 
               Objects.equals(available, that.available) && 
               Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(skuCode, requiredQuantity, available, timestamp);
    }

    @Override
    public String toString() {
        return "ProductAvailabilityResponse{" +
                "skuCode='" + skuCode + '\'' +
                ", requiredQuantity=" + requiredQuantity +
                ", available=" + available +
                ", timestamp=" + timestamp +
                '}';
    }
}

