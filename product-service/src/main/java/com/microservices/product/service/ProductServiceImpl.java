package com.microservices.product.service;

import com.microservices.product.dto.ProductRequest;
import com.microservices.product.dto.ProductResponse;
import com.microservices.product.entity.Product;
import com.microservices.product.exception.InsufficientStockException;
import com.microservices.product.exception.InvalidProductDataException;
import com.microservices.product.exception.ProductNotFoundException;
import com.microservices.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;



@Service
public class ProductServiceImpl implements ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {
        // Validate input data
        validateProductRequest(productRequest);
        
        Product product = Product.builder()
                .name(productRequest.getName())
                .description(productRequest.getDescription())
                .skuCode(productRequest.getSkuCode())
                .price(productRequest.getPrice())
                .quantity(productRequest.getQuantity())
                .pictureUrl(productRequest.getPictureUrl())
                .additionalFields(productRequest.getAdditionalFields())
                .build();
        productRepository.save(product);
        log.info("Product created successfully with skuCode: {}", productRequest.getSkuCode());
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                                   product.getSkuCode(), product.getPrice(), product.getQuantity(), 
                                   product.getPictureUrl(), product.getVersion(), product.getAdditionalFields());
    }

    @Override
    public Page<ProductResponse> getAllProducts(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? 
            Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productsPage = productRepository.findAll(pageable);
        
        return productsPage.map(product -> new ProductResponse(product.getId(), product.getName(), 
                                product.getDescription(), product.getSkuCode(), product.getPrice(), 
                                product.getQuantity(), product.getPictureUrl(), product.getVersion(), product.getAdditionalFields()));
    }

    @Override
    public ProductResponse getProductById(String id) {
        Optional<Product> product = productRepository.findById(id);
        
        if (product.isEmpty()) {
            log.error("Product not found with id: {}", id);
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        
        Product foundProduct = product.get();
        log.info("Product retrieved successfully with id: {}", id);
        
        return new ProductResponse(foundProduct.getId(), foundProduct.getName(), 
                                 foundProduct.getDescription(), foundProduct.getSkuCode(), 
                                 foundProduct.getPrice(), foundProduct.getQuantity(), 
                                 foundProduct.getPictureUrl(), foundProduct.getVersion(), foundProduct.getAdditionalFields());
    }

    @Override
    public ProductResponse getProductBySkuCode(String skuCode) {
        Optional<Product> product = productRepository.findBySkuCode(skuCode);
        
        if (product.isEmpty()) {
            log.error("Product not found with skuCode: {}", skuCode);
            throw new ProductNotFoundException("Product not found with skuCode: " + skuCode);
        }
        
        Product foundProduct = product.get();
        log.info("Product retrieved successfully with skuCode: {}", skuCode);
        
        return new ProductResponse(foundProduct.getId(), foundProduct.getName(), 
                                 foundProduct.getDescription(), foundProduct.getSkuCode(), 
                                 foundProduct.getPrice(), foundProduct.getQuantity(), 
                                 foundProduct.getPictureUrl(), foundProduct.getVersion(), foundProduct.getAdditionalFields());
    }

    @Override
    public boolean checkProductAvailability(String skuCode, int requiredQuantity) {
        Optional<Product> product = productRepository.findBySkuCode(skuCode);
        
        if (product.isEmpty()) {
            log.warn("Product availability check failed - product not found with skuCode: {}", skuCode);
            return false;
        }
        
        Product foundProduct = product.get();
        boolean isAvailable = foundProduct.getQuantity() >= requiredQuantity;
        
        if (isAvailable) {
            log.info("Product availability check passed - skuCode: {}, available: {}, required: {}", 
                    skuCode, foundProduct.getQuantity(), requiredQuantity);
        } else {
            log.warn("Product availability check failed - skuCode: {}, available: {}, required: {}", 
                    skuCode, foundProduct.getQuantity(), requiredQuantity);
        }
        
        return isAvailable;
    }

    @Override
    public ProductResponse updateProduct(String id, ProductRequest productRequest) {
        // Validate input data
        validateProductRequest(productRequest);
        
        Optional<Product> existingProduct = productRepository.findById(id);
        
        if (existingProduct.isEmpty()) {
            log.error("Product not found with id: {}", id);
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        
        Product product = existingProduct.get();
        product.setName(productRequest.getName());
        product.setDescription(productRequest.getDescription());
        product.setSkuCode(productRequest.getSkuCode());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());
        product.setPictureUrl(productRequest.getPictureUrl());
        product.setAdditionalFields(productRequest.getAdditionalFields());
        
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with id: {}", id);
        
        return new ProductResponse(updatedProduct.getId(), updatedProduct.getName(), 
                                 updatedProduct.getDescription(), updatedProduct.getSkuCode(), 
                                 updatedProduct.getPrice(), updatedProduct.getQuantity(), 
                                 updatedProduct.getPictureUrl(), updatedProduct.getVersion(), updatedProduct.getAdditionalFields());
    }

    @Override
    public void deleteProduct(String id) {
        Optional<Product> existingProduct = productRepository.findById(id);
        
        if (existingProduct.isEmpty()) {
            log.error("Product not found with id: {}", id);
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        
        productRepository.deleteById(id);
        log.info("Product deleted successfully with id: {}", id);
    }

    @Override
    @Retryable(value = {OptimisticLockingFailureException.class}, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public void reduceProductQuantity(String skuCode, int quantity) {
        log.debug("Attempting to reduce product quantity - skuCode: {}, quantity: {}", skuCode, quantity);
        
        Optional<Product> productOpt = productRepository.findBySkuCode(skuCode);
        
        if (productOpt.isEmpty()) {
            log.error("Cannot reduce quantity - product not found with skuCode: {}", skuCode);
            throw new ProductNotFoundException("Product not found with skuCode: " + skuCode);
        }
        
        Product product = productOpt.get();
        int currentQuantity = product.getQuantity();
        
        if (currentQuantity < quantity) {
            log.error("Cannot reduce quantity - insufficient stock. skuCode: {}, current: {}, requested: {}", 
                     skuCode, currentQuantity, quantity);
            throw new InsufficientStockException(String.format("Insufficient stock for product with skuCode: %s. Available: %d, Required: %d", 
                    skuCode, currentQuantity, quantity));
        }
        
        product.setQuantity(currentQuantity - quantity);
        
        try {
            productRepository.save(product);
            log.info("Product quantity reduced successfully - skuCode: {}, reduced by: {}, new quantity: {}, version: {}", 
                    skuCode, quantity, product.getQuantity(), product.getVersion());
        } catch (OptimisticLockingFailureException e) {
            log.warn("Optimistic locking failure while reducing quantity for skuCode: {}. Will retry...", skuCode);
            throw e; // This will trigger the @Retryable mechanism
        }
    }

    @Override
    @Retryable(value = {OptimisticLockingFailureException.class}, maxAttempts = 3, backoff = @Backoff(delay = 100))
    public void increaseProductQuantity(String skuCode, int quantity) {
        log.debug("Attempting to increase product quantity - skuCode: {}, quantity: {}", skuCode, quantity);
        
        Optional<Product> productOpt = productRepository.findBySkuCode(skuCode);
        
        if (productOpt.isEmpty()) {
            log.error("Cannot increase quantity - product not found with skuCode: {}", skuCode);
            throw new ProductNotFoundException("Product not found with skuCode: " + skuCode);
        }
        
        Product product = productOpt.get();
        int currentQuantity = product.getQuantity();
        product.setQuantity(currentQuantity + quantity);
        
        try {
            productRepository.save(product);
            log.info("Product quantity increased successfully - skuCode: {}, increased by: {}, new quantity: {}, version: {}", 
                    skuCode, quantity, product.getQuantity(), product.getVersion());
        } catch (OptimisticLockingFailureException e) {
            log.warn("Optimistic locking failure while increasing quantity for skuCode: {}. Will retry...", skuCode);
            throw e; // This will trigger the @Retryable mechanism
        }
    }

    private void validateProductRequest(ProductRequest productRequest) {
        if (productRequest == null) {
            throw new InvalidProductDataException("Product request cannot be null");
        }
        
        if (productRequest.getName() == null || productRequest.getName().trim().isEmpty()) {
            throw new InvalidProductDataException("Product name cannot be null or empty");
        }
        
        if (productRequest.getSkuCode() == null || productRequest.getSkuCode().trim().isEmpty()) {
            throw new InvalidProductDataException("Product SKU code cannot be null or empty");
        }
        
        if (productRequest.getPrice() == null || productRequest.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new InvalidProductDataException("Product price cannot be null or negative");
        }
        
        if (productRequest.getQuantity() == null || productRequest.getQuantity() < 0) {
            throw new InvalidProductDataException("Product quantity cannot be null or negative");
        }
        
        // Validate additional fields don't contain reserved field names
        if (productRequest.getAdditionalFields() != null && !productRequest.getAdditionalFields().isEmpty()) {
            validateAdditionalFields(productRequest.getAdditionalFields());
        }
    }
    
    private void validateAdditionalFields(Map<String, Object> additionalFields) {
        // Reserved field names that cannot be overridden
        Set<String> reservedFields = Set.of("id", "name", "description", "skuCode", "price", "quantity", "pictureUrl");
        
        for (String fieldName : additionalFields.keySet()) {
            if (reservedFields.contains(fieldName)) {
                throw new InvalidProductDataException("Field name '" + fieldName + "' is reserved and cannot be used as an additional field");
            }
            
            // Validate field name format (alphanumeric and underscores only)
            if (!fieldName.matches("^[a-zA-Z][a-zA-Z0-9_]*$")) {
                throw new InvalidProductDataException("Additional field name '" + fieldName + "' is invalid. Field names must start with a letter and contain only letters, numbers, and underscores");
            }
            
            // Validate field name length
            if (fieldName.length() > 50) {
                throw new InvalidProductDataException("Additional field name '" + fieldName + "' is too long. Maximum length is 50 characters");
            }
            
            // Validate field value (basic validation - no null values)
            Object value = additionalFields.get(fieldName);
            if (value == null) {
                throw new InvalidProductDataException("Additional field '" + fieldName + "' cannot have a null value");
            }
        }
        
        // Limit the number of additional fields
        if (additionalFields.size() > 10) {
            throw new InvalidProductDataException("Too many additional fields. Maximum allowed is 10 additional fields");
        }
    }
}
