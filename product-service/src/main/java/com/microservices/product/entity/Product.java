package com.microservices.product.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Document(value = "product")
public class Product {
    @Id
    private String id;
    private String name;
    private String description;
    @Indexed(unique = true)
    private String skuCode;
    private BigDecimal price;
    private Integer quantity;
    private String pictureUrl;
    
    @Version
    private Long version;
    
    // Map to store additional dynamic fields
    // MongoDB will automatically store these as top-level fields in the document
    @JsonIgnore
    private Map<String, Object> additionalFields = new HashMap<>();

    // Default constructor
    public Product() {
        this.additionalFields = new HashMap<>();
    }

    // All-args constructor
    public Product(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.version = null; // Let MongoDB handle version initialization
        this.additionalFields = new HashMap<>();
    }
    
    // Constructor with additional fields
    public Product(String id, String name, String description, String skuCode, BigDecimal price, Integer quantity, String pictureUrl, Map<String, Object> additionalFields) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.skuCode = skuCode;
        this.price = price;
        this.quantity = quantity;
        this.pictureUrl = pictureUrl;
        this.version = null; // Let MongoDB handle version initialization
        this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
    }

    // Builder pattern
    public static ProductBuilder builder() {
        return new ProductBuilder();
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
        Product product = (Product) o;
        return Objects.equals(id, product.id) &&
                Objects.equals(name, product.name) &&
                Objects.equals(description, product.description) &&
                Objects.equals(skuCode, product.skuCode) &&
                Objects.equals(price, product.price) &&
                Objects.equals(quantity, product.quantity) &&
                Objects.equals(pictureUrl, product.pictureUrl) &&
                Objects.equals(version, product.version) &&
                Objects.equals(additionalFields, product.additionalFields);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, skuCode, price, quantity, pictureUrl, version, additionalFields);
    }

    // toString
    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", skuCode='" + skuCode + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                ", pictureUrl='" + pictureUrl + '\'' +
                ", version=" + version +
                ", additionalFields=" + additionalFields +
                '}';
    }

    // Builder class
    public static class ProductBuilder {
        private String id;
        private String name;
        private String description;
        private String skuCode;
        private BigDecimal price;
        private Integer quantity;
        private String pictureUrl;
        private Map<String, Object> additionalFields = new HashMap<>();

        public ProductBuilder id(String id) {
            this.id = id;
            return this;
        }

        public ProductBuilder name(String name) {
            this.name = name;
            return this;
        }

        public ProductBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ProductBuilder skuCode(String skuCode) {
            this.skuCode = skuCode;
            return this;
        }

        public ProductBuilder price(BigDecimal price) {
            this.price = price;
            return this;
        }

        public ProductBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ProductBuilder pictureUrl(String pictureUrl) {
            this.pictureUrl = pictureUrl;
            return this;
        }
        
        public ProductBuilder additionalFields(Map<String, Object> additionalFields) {
            this.additionalFields = additionalFields != null ? new HashMap<>(additionalFields) : new HashMap<>();
            return this;
        }
        
        public ProductBuilder additionalField(String key, Object value) {
            if (this.additionalFields == null) {
                this.additionalFields = new HashMap<>();
            }
            this.additionalFields.put(key, value);
            return this;
        }

        public Product build() {
            return new Product(id, name, description, skuCode, price, quantity, pictureUrl, additionalFields);
        }
    }
}
