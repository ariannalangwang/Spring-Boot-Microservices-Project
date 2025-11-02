package com.microservices.product.service;

import com.microservices.product.dto.ProductRequest;
import com.microservices.product.dto.ProductResponse;
import org.springframework.data.domain.Page;

public interface ProductService {
    ProductResponse createProduct(ProductRequest productRequest);
    Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String sortDir);
    ProductResponse getProductById(String id);
    ProductResponse getProductBySkuCode(String skuCode);

    boolean checkProductAvailability(String skuCode, int requiredQuantity);
    ProductResponse updateProduct(String id, ProductRequest productRequest);
    void deleteProduct(String id);
    
    // Inventory management methods for Kafka events
    void reduceProductQuantity(String skuCode, int quantity);
    void increaseProductQuantity(String skuCode, int quantity);
}
