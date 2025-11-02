package com.microservices.order.client;

import com.microservices.order.dto.ProductAvailabilityResponse;
import com.microservices.order.dto.ProductDetailsResponse;
import com.microservices.order.exception.ProductServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ProductClientFallback implements ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClientFallback.class);

    @Override
    public ProductAvailabilityResponse checkProductAvailability(String skuCode, Integer quantity) {
        log.warn("Product service is unavailable. Using fallback for SKU: {}, quantity: {}", skuCode, quantity);
        
        // Return unavailable response to prevent order placement when product service is down
        // This is a safe fallback that prevents potentially invalid orders
        return new ProductAvailabilityResponse(
            skuCode,
            quantity,
            false, // Mark as unavailable to prevent order placement
            LocalDateTime.now()
        );
    }

    @Override
    public ProductDetailsResponse getProductBySkuCode(String skuCode) {
        log.error("Product service is unavailable. Cannot retrieve product details for SKU: {}", skuCode);
        
        // Throw exception for product details fallback as we cannot safely assume product data
        // This prevents order placement with potentially incorrect data
        throw new ProductServiceException("Product service is unavailable. Unable to retrieve product details for SKU: " + skuCode);
    }
}
