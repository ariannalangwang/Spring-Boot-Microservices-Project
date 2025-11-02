package com.microservices.order.dto;

import java.math.BigDecimal;
import java.util.Objects;

public class ProductDetailsResponse {
    private String id;
    private String name;
    private String description;
    private String skuCode;
    private BigDecimal price;
    private Integer quantity;
    private String pictureUrl;

    // Default constructor
    public ProductDetailsResponse() {
    }

    // All-args constructor
    public ProductDetailsResponse(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductDetailsResponse that = (ProductDetailsResponse) o;
        return Objects.equals(id, that.id) && 
               Objects.equals(name, that.name) && 
               Objects.equals(description, that.description) && 
               Objects.equals(skuCode, that.skuCode) && 
               Objects.equals(price, that.price) && 
               Objects.equals(quantity, that.quantity) && 
               Objects.equals(pictureUrl, that.pictureUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, skuCode, price, quantity, pictureUrl);
    }

    @Override
    public String toString() {
        return "ProductDetailsResponse{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", pictureUrl='" + pictureUrl + '\'' +
                '}';
    }
}
