package com.microservices.order.client;

import com.microservices.order.config.FeignConfig;
import com.microservices.order.dto.ProductAvailabilityResponse;
import com.microservices.order.dto.ProductDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", configuration = FeignConfig.class, fallback = ProductClientFallback.class)
public interface ProductClient {

    @GetMapping("/api/products/availability/{skuCode}")
    ProductAvailabilityResponse checkProductAvailability(@PathVariable("skuCode") String skuCode, @RequestParam("quantity") Integer quantity);
    
    @GetMapping("/api/products/sku/{skuCode}")
    ProductDetailsResponse getProductBySkuCode(@PathVariable("skuCode") String skuCode);
}

