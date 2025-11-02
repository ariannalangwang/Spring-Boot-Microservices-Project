package com.microservices.product.config;

import com.microservices.product.entity.Product;
import org.bson.Document;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions customConversions() {
        return new MongoCustomConversions(Arrays.asList(
                new ProductWriteConverter(),
                new ProductReadConverter()
        ));
    }

    public static class ProductWriteConverter implements Converter<Product, Document> {
        @Override
        public Document convert(Product product) {
            Document document = new Document();
            
            // Add core fields
            if (product.getId() != null) {
                document.put("_id", product.getId());
            }
            document.put("name", product.getName());
            document.put("description", product.getDescription());
            document.put("skuCode", product.getSkuCode());
            document.put("price", product.getPrice());
            document.put("quantity", product.getQuantity());
            document.put("pictureUrl", product.getPictureUrl());
            
            // Add additional fields as top-level fields
            if (product.getAdditionalFields() != null) {
                for (Map.Entry<String, Object> entry : product.getAdditionalFields().entrySet()) {
                    document.put(entry.getKey(), entry.getValue());
                }
            }
            
            return document;
        }
    }

    public static class ProductReadConverter implements Converter<Document, Product> {
        @Override
        public Product convert(Document document) {
            Product product = new Product();
            
            // Set core fields
            product.setId(document.getObjectId("_id") != null ? document.getObjectId("_id").toString() : null);
            product.setName(document.getString("name"));
            product.setDescription(document.getString("description"));
            product.setSkuCode(document.getString("skuCode"));
            
            // Handle price conversion
            Object priceObj = document.get("price");
            if (priceObj instanceof BigDecimal) {
                product.setPrice((BigDecimal) priceObj);
            } else if (priceObj instanceof Number) {
                product.setPrice(new BigDecimal(priceObj.toString()));
            }
            
            product.setQuantity(document.getInteger("quantity"));
            product.setPictureUrl(document.getString("pictureUrl"));
            
            // Extract additional fields (any field not in the core fields)
            Map<String, Object> additionalFields = new HashMap<>();
            for (Map.Entry<String, Object> entry : document.entrySet()) {
                String key = entry.getKey();
                if (!isCoreField(key)) {
                    additionalFields.put(key, entry.getValue());
                }
            }
            product.setAdditionalFields(additionalFields);
            
            return product;
        }
        
        private boolean isCoreField(String fieldName) {
            return fieldName.equals("_id") || 
                   fieldName.equals("name") || 
                   fieldName.equals("description") || 
                   fieldName.equals("skuCode") || 
                   fieldName.equals("price") || 
                   fieldName.equals("quantity") || 
                   fieldName.equals("pictureUrl") ||
                   fieldName.equals("_class"); // MongoDB adds this field automatically
        }
    }
}
