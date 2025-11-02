package com.microservices.product.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProductRequest {
    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;
    
    @Size(max = 500, message = "Product description cannot exceed 500 characters")
    private String description;
    
    @NotBlank(message = "SKU code is required")
    @Pattern(regexp = "^[A-Z0-9_-]+$", message = "SKU code must contain only uppercase letters, numbers, underscores, and hyphens")
    @Size(min = 3, max = 50, message = "SKU code must be between 3 and 50 characters")
    private String skuCode;
    
    @NotNull(message = "Product price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Product price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Product price must have at most 10 integer digits and 2 decimal places")
    private BigDecimal price;
    
    @NotNull(message = "Product quantity is required")
    @Min(value = 0, message = "Product quantity cannot be negative")
    private Integer quantity;
    
    @Size(max = 255, message = "Picture URL cannot exceed 255 characters")
    private String pictureUrl;
    
    // Map to store additional dynamic fields
    private Map<String, Object> additionalFields = new HashMap<>();

    // Default constructor
    public ProductRequest() {
        this.additionalFields = new HashMap<>();
    }

    // All-args constructor
    public ProductRequest(String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl) {
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.additionalFields = new HashMap<>();
    }
    
    // Constructor with additional fields
    public ProductRequest(String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl, Map<String, Object> additionalFields) {
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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

    public String getPictureUrl() {
        return pictureUrl;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }
    
    // Additional fields getters and setters for JSON handling
    @JsonAnyGetter
    public Map<String, Object> getAdditionalFields() {
        return additionalFields;
    }
    
    @JsonAnySetter
    public void setAdditionalField(String key, Object value) {
        if (additionalFields == null) {
            additionalFields = new HashMap<>();
        }
        additionalFields.put(key, value);
    }
    
    public void setAdditionalFields(Map<String, Object> additionalFields) {
        this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductRequest that = (ProductRequest) o;
        return Objects.equals(name, that.name) &&
                Objects.equals(description, that.description) &&
                Objects.equals(skuCode, that.skuCode) &&
                Objects.equals(price, that.price) &&
                Objects.equals(quantity, that.quantity) &&
                Objects.equals(pictureUrl, that.pictureUrl) &&
                Objects.equals(additionalFields, that.additionalFields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, skuCode, price, quantity, pictureUrl, additionalFields);
    }

    // toString
    @Override
    public String toString() {
        return "ProductRequest{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", pictureUrl='" + pictureUrl + '\'' +
                ", additionalFields=" + additionalFields +
                '}';
    }
}
