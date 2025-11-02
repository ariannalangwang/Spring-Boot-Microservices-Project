package com.microservices.product.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ProductResponse {
    private String id;
    private String name;
    private String description;
    private String skuCode;
    private BigDecimal price;
    private Integer quantity;
    private String pictureUrl;
    private Long version;
    
    // Map to store additional dynamic fields
    private Map<String, Object> additionalFields = new HashMap<>();

    // Default constructor
    public ProductResponse() {
        this.additionalFields = new HashMap<>();
    }

    // All-args constructor
    public ProductResponse(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.version = null;
        this.additionalFields = new HashMap<>();
    }
    
    // Constructor with additional fields
    public ProductResponse(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl, Map<String, Object> additionalFields) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.version = null;
        this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
    }
    
    // Constructor with version and additional fields
    public ProductResponse(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl, Long version, Map<String, Object> additionalFields) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.version = version;
        this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
    }

    // Getters
    public String getId() {
        return id;
    }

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

    public Long getVersion() {
        return version;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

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

    public void setVersion(Long version) {
        this.version = version;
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
        ProductResponse that = (ProductResponse) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(description, that.description) &&
                Objects.equals(skuCode, that.skuCode) &&
                Objects.equals(price, that.price) &&
                Objects.equals(quantity, that.quantity) &&
                Objects.equals(pictureUrl, that.pictureUrl) &&
                Objects.equals(additionalFields, that.additionalFields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, skuCode, price, quantity, pictureUrl, additionalFields);
    }

    // toString
    @Override
    public String toString() {
        return "ProductResponse{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", pictureUrl='" + pictureUrl + '\'' +
                ", additionalFields=" + additionalFields +
                '}';
    }
}
