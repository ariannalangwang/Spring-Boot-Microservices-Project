package com.microservices.product.controller;

import com.microservices.product.annotation.RequireRole;
import com.microservices.product.dto.ProductRequest;
import com.microservices.product.dto.ProductResponse;
import com.microservices.product.service.ProductService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("service", "product-service");
        healthStatus.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(healthStatus);
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Page<ProductResponse> productResponses = productService.getAllProducts(page, size, sortBy, sortDir);
        return new ResponseEntity<>(productResponses, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable @NotBlank(message = "Product ID cannot be blank") String id) {
        ProductResponse productResponse = productService.getProductById(id);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @GetMapping("/sku/{skuCode}")
    public ResponseEntity<ProductResponse> getProductBySkuCode(@PathVariable @NotBlank(message = "SKU code cannot be blank") String skuCode) {
        ProductResponse productResponse = productService.getProductBySkuCode(skuCode);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @GetMapping("/availability/{skuCode}")
    public ResponseEntity<Map<String, Object>> checkProductAvailability(
            @PathVariable @NotBlank(message = "SKU code cannot be blank") String skuCode,
            @RequestParam @Min(value = 1, message = "Quantity must be at least 1") int quantity) {
        boolean isAvailable = productService.checkProductAvailability(skuCode, quantity);
        
        Map<String, Object> response = new HashMap<>();
        response.put("skuCode", skuCode);
        response.put("requiredQuantity", quantity);
        response.put("available", isAvailable);
        response.put("timestamp", LocalDateTime.now().toString());
        
        return new ResponseEntity<>(response, isAvailable ? HttpStatus.OK : HttpStatus.NOT_FOUND);
    }

    @PostMapping
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest productRequest) {
        ProductResponse productResponse = productService.createProduct(productRequest);
        return new ResponseEntity<>(productResponse, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<ProductResponse> updateProduct(@PathVariable @NotBlank(message = "Product ID cannot be blank") String id, @Valid @RequestBody ProductRequest productRequest) {
        ProductResponse productResponse = productService.updateProduct(id, productRequest);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public ResponseEntity<Void> deleteProduct(@PathVariable @NotBlank(message = "Product ID cannot be blank") String id) {
        productService.deleteProduct(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}