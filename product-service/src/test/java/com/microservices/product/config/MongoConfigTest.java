package com.microservices.product.config;

import com.microservices.product.entity.Product;
import org.bson.Document;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MongoConfig Tests")
class MongoConfigTest {

    @Test
    @DisplayName("Should convert Product to Document with additional fields as top-level")
    void productWriteConverter_WithAdditionalFields_ShouldFlattenFields() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("type", "bulk");
        additionalFields.put("weight", 1.5);
        additionalFields.put("brand", "Disney");

        Product product = Product.builder()
                .name("Test Product")
                .description("Test Description")
                .skuCode("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .quantity(10)
                .pictureUrl("http://example.com/picture.jpg")
                .additionalFields(additionalFields)
                .build();

        MongoConfig.ProductWriteConverter converter = new MongoConfig.ProductWriteConverter();

        // When
        Document document = converter.convert(product);

        // Then
        assertThat(document).isNotNull();
        assertThat(document.getString("name")).isEqualTo("Test Product");
        assertThat(document.getString("skuCode")).isEqualTo("TEST-SKU-001");
        
        // Additional fields should be at top level
        assertThat(document.getString("type")).isEqualTo("bulk");
        assertThat(document.getDouble("weight")).isEqualTo(1.5);
        assertThat(document.getString("brand")).isEqualTo("Disney");
        
        // Should not have nested additionalFields
        assertThat(document.containsKey("additionalFields")).isFalse();
    }

    @Test
    @DisplayName("Should convert Document to Product with additional fields extracted")
    void productReadConverter_WithTopLevelAdditionalFields_ShouldExtractToMap() {
        // Given
        Document document = new Document();
        document.put("name", "Test Product");
        document.put("description", "Test Description");
        document.put("skuCode", "TEST-SKU-001");
        document.put("price", new BigDecimal("99.99"));
        document.put("quantity", 10);
        document.put("pictureUrl", "http://example.com/picture.jpg");
        
        // Additional fields at top level
        document.put("type", "bulk");
        document.put("weight", 1.5);
        document.put("brand", "Disney");

        MongoConfig.ProductReadConverter converter = new MongoConfig.ProductReadConverter();

        // When
        Product product = converter.convert(document);

        // Then
        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("Test Product");
        assertThat(product.getSkuCode()).isEqualTo("TEST-SKU-001");
        
        // Additional fields should be extracted into the map
        assertThat(product.getAdditionalFields()).isNotNull();
        assertThat(product.getAdditionalFields().get("type")).isEqualTo("bulk");
        assertThat(product.getAdditionalFields().get("weight")).isEqualTo(1.5);
        assertThat(product.getAdditionalFields().get("brand")).isEqualTo("Disney");
    }
}
