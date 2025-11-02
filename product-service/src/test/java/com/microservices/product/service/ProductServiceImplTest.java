package com.microservices.product.service;

import com.microservices.product.dto.ProductRequest;
import com.microservices.product.dto.ProductResponse;
import com.microservices.product.entity.Product;
import com.microservices.product.exception.InsufficientStockException;
import com.microservices.product.exception.InvalidProductDataException;
import com.microservices.product.exception.ProductNotFoundException;
import com.microservices.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;
    private ProductRequest testProductRequest;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id("1")
                .name("Test Product")
                .description("Test Description")
                .skuCode("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .quantity(10)
                .pictureUrl("http://example.com/picture.jpg")
                .additionalFields(new HashMap<>())
                .build();

        testProductRequest = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                new HashMap<>()
        );
    }

    @Test
    @DisplayName("Should create product successfully with valid request")
    void createProduct_WithValidRequest_ShouldReturnProductResponse() {
        // Given
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        ProductResponse result = productService.createProduct(testProductRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(testProductRequest.getName());
        assertThat(result.getDescription()).isEqualTo(testProductRequest.getDescription());
        assertThat(result.getSkuCode()).isEqualTo(testProductRequest.getSkuCode());
        assertThat(result.getPrice()).isEqualTo(testProductRequest.getPrice());
        assertThat(result.getQuantity()).isEqualTo(testProductRequest.getQuantity());
        assertThat(result.getPictureUrl()).isEqualTo(testProductRequest.getPictureUrl());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when product request is null")
    void createProduct_WithNullRequest_ShouldThrowInvalidProductDataException() {
        // When & Then
        assertThatThrownBy(() -> productService.createProduct(null))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product request cannot be null");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when product name is null")
    void createProduct_WithNullName_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setName(null);

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product name cannot be null or empty");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when product name is empty")
    void createProduct_WithEmptyName_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setName("   ");

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product name cannot be null or empty");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when SKU code is null")
    void createProduct_WithNullSkuCode_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setSkuCode(null);

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product SKU code cannot be null or empty");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when price is negative")
    void createProduct_WithNegativePrice_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setPrice(new BigDecimal("-10.00"));

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product price cannot be null or negative");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when quantity is negative")
    void createProduct_WithNegativeQuantity_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setQuantity(-5);

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product quantity cannot be null or negative");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should return paginated products with correct sorting")
    void getAllProducts_WithValidPagination_ShouldReturnPagedResponse() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products, PageRequest.of(0, 10, Sort.by("name").ascending()), 1);
        
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // When
        Page<ProductResponse> result = productService.getAllProducts(0, 10, "name", "ASC");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo(testProduct.getName());
        assertThat(result.getTotalElements()).isEqualTo(1);

        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return paginated products with descending sort")
    void getAllProducts_WithDescendingSort_ShouldReturnCorrectlySortedProducts() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products, PageRequest.of(0, 10, Sort.by("price").descending()), 1);
        
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // When
        Page<ProductResponse> result = productService.getAllProducts(0, 10, "price", "DESC");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);

        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return product by ID when product exists")
    void getProductById_WithExistingId_ShouldReturnProductResponse() {
        // Given
        when(productRepository.findById("1")).thenReturn(Optional.of(testProduct));

        // When
        ProductResponse result = productService.getProductById("1");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getName()).isEqualTo(testProduct.getName());

        verify(productRepository).findById("1");
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when product does not exist")
    void getProductById_WithNonExistingId_ShouldThrowProductNotFoundException() {
        // Given
        when(productRepository.findById("999")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.getProductById("999"))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found with id: 999");

        verify(productRepository).findById("999");
    }

    @Test
    @DisplayName("Should return true when product is available with sufficient quantity")
    void checkProductAvailability_WithSufficientStock_ShouldReturnTrue() {
        // Given
        when(productRepository.findBySkuCode("TEST-SKU-001")).thenReturn(Optional.of(testProduct));

        // When
        boolean result = productService.checkProductAvailability("TEST-SKU-001", 5);

        // Then
        assertThat(result).isTrue();
        verify(productRepository).findBySkuCode("TEST-SKU-001");
    }

    @Test
    @DisplayName("Should return false when product is available but has insufficient quantity")
    void checkProductAvailability_WithInsufficientStock_ShouldReturnFalse() {
        // Given
        when(productRepository.findBySkuCode("TEST-SKU-001")).thenReturn(Optional.of(testProduct));

        // When
        boolean result = productService.checkProductAvailability("TEST-SKU-001", 15);

        // Then
        assertThat(result).isFalse();
        verify(productRepository).findBySkuCode("TEST-SKU-001");
    }

    @Test
    @DisplayName("Should return false when product does not exist")
    void checkProductAvailability_WithNonExistingProduct_ShouldReturnFalse() {
        // Given
        when(productRepository.findBySkuCode("NON-EXISTING")).thenReturn(Optional.empty());

        // When
        boolean result = productService.checkProductAvailability("NON-EXISTING", 5);

        // Then
        assertThat(result).isFalse();
        verify(productRepository).findBySkuCode("NON-EXISTING");
    }

    @Test
    @DisplayName("Should update product successfully when product exists")
    void updateProduct_WithExistingProduct_ShouldReturnUpdatedProductResponse() {
        // Given
        Product updatedProduct = Product.builder()
                .id("1")
                .name("Updated Product")
                .description("Updated Description")
                .skuCode("UPDATED-SKU-001")
                .price(new BigDecimal("199.99"))
                .quantity(20)
                .pictureUrl("http://example.com/updated.jpg")
                .additionalFields(new HashMap<>())
                .build();

        ProductRequest updateRequest = new ProductRequest(
                "Updated Product",
                "Updated Description",
                "UPDATED-SKU-001",
                new BigDecimal("199.99"),
                20,
                "http://example.com/updated.jpg",
                new HashMap<>()
        );

        when(productRepository.findById("1")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        ProductResponse result = productService.updateProduct("1", updateRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Product");
        assertThat(result.getDescription()).isEqualTo("Updated Description");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("199.99"));

        verify(productRepository).findById("1");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when updating non-existing product")
    void updateProduct_WithNonExistingProduct_ShouldThrowProductNotFoundException() {
        // Given
        when(productRepository.findById("999")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.updateProduct("999", testProductRequest))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found with id: 999");

        verify(productRepository).findById("999");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InvalidProductDataException when updating with invalid data")
    void updateProduct_WithInvalidData_ShouldThrowInvalidProductDataException() {
        // Given
        testProductRequest.setName(null);

        // When & Then
        assertThatThrownBy(() -> productService.updateProduct("1", testProductRequest))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessage("Product name cannot be null or empty");

        verify(productRepository, never()).findById(anyString());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should delete product successfully when product exists")
    void deleteProduct_WithExistingProduct_ShouldDeleteSuccessfully() {
        // Given
        when(productRepository.findById("1")).thenReturn(Optional.of(testProduct));
        doNothing().when(productRepository).deleteById("1");

        // When
        productService.deleteProduct("1");

        // Then
        verify(productRepository).findById("1");
        verify(productRepository).deleteById("1");
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when deleting non-existing product")
    void deleteProduct_WithNonExistingProduct_ShouldThrowProductNotFoundException() {
        // Given
        when(productRepository.findById("999")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.deleteProduct("999"))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found with id: 999");

        verify(productRepository).findById("999");
        verify(productRepository, never()).deleteById(anyString());
    }

    @Test
    @DisplayName("Should reduce product quantity successfully when product exists and has sufficient stock")
    void reduceProductQuantity_WithSufficientStock_ShouldReduceQuantitySuccessfully() {
        // Given
        Product updatedProduct = Product.builder()
                .id("1")
                .name("Test Product")
                .description("Test Description")
                .skuCode("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .quantity(5) // reduced from 10 to 5
                .pictureUrl("http://example.com/picture.jpg")
                .additionalFields(new HashMap<>())
                .build();

        when(productRepository.findBySkuCode("TEST-SKU-001")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        productService.reduceProductQuantity("TEST-SKU-001", 5);

        // Then
        verify(productRepository).findBySkuCode("TEST-SKU-001");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when reducing quantity exceeds available stock")
    void reduceProductQuantity_WithInsufficientStock_ShouldThrowInsufficientStockException() {
        // Given
        when(productRepository.findBySkuCode("TEST-SKU-001")).thenReturn(Optional.of(testProduct));

        // When & Then
        assertThatThrownBy(() -> productService.reduceProductQuantity("TEST-SKU-001", 15))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock for product with skuCode: TEST-SKU-001");

        verify(productRepository).findBySkuCode("TEST-SKU-001");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when reducing quantity for non-existing product")
    void reduceProductQuantity_WithNonExistingProduct_ShouldThrowProductNotFoundException() {
        // Given
        when(productRepository.findBySkuCode("NON-EXISTING")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.reduceProductQuantity("NON-EXISTING", 5))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found with skuCode: NON-EXISTING");

        verify(productRepository).findBySkuCode("NON-EXISTING");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should increase product quantity successfully when product exists")
    void increaseProductQuantity_WithExistingProduct_ShouldIncreaseQuantitySuccessfully() {
        // Given
        Product updatedProduct = Product.builder()
                .id("1")
                .name("Test Product")
                .description("Test Description")
                .skuCode("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .quantity(15) // increased from 10 to 15
                .pictureUrl("http://example.com/picture.jpg")
                .additionalFields(new HashMap<>())
                .build();

        when(productRepository.findBySkuCode("TEST-SKU-001")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        productService.increaseProductQuantity("TEST-SKU-001", 5);

        // Then
        verify(productRepository).findBySkuCode("TEST-SKU-001");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw ProductNotFoundException when increasing quantity for non-existing product")
    void increaseProductQuantity_WithNonExistingProduct_ShouldThrowProductNotFoundException() {
        // Given
        when(productRepository.findBySkuCode("NON-EXISTING")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.increaseProductQuantity("NON-EXISTING", 5))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product not found with skuCode: NON-EXISTING");

        verify(productRepository).findBySkuCode("NON-EXISTING");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should create product with additional fields successfully")
    void createProduct_WithAdditionalFields_ShouldReturnProductResponseWithAdditionalFields() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("color", "red");
        additionalFields.put("weight", 1.5);
        additionalFields.put("brand", "Disney");

        ProductRequest requestWithAdditionalFields = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                additionalFields
        );

        Product productWithAdditionalFields = Product.builder()
                .id("1")
                .name("Test Product")
                .description("Test Description")
                .skuCode("TEST-SKU-001")
                .price(new BigDecimal("99.99"))
                .quantity(10)
                .pictureUrl("http://example.com/picture.jpg")
                .additionalFields(additionalFields)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(productWithAdditionalFields);

        // When
        ProductResponse result = productService.createProduct(requestWithAdditionalFields);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Product");
        assertThat(result.getAdditionalFields()).isNotNull();
        assertThat(result.getAdditionalFields().get("color")).isEqualTo("red");
        assertThat(result.getAdditionalFields().get("weight")).isEqualTo(1.5);
        assertThat(result.getAdditionalFields().get("brand")).isEqualTo("Disney");

        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should reject product creation with reserved field names in additional fields")
    void createProduct_WithReservedFieldNames_ShouldThrowInvalidProductDataException() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("name", "Reserved Field");  // This is a reserved field

        ProductRequest requestWithReservedField = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                additionalFields
        );

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(requestWithReservedField))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessageContaining("Field name 'name' is reserved and cannot be used as an additional field");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should reject product creation with too many additional fields")
    void createProduct_WithTooManyAdditionalFields_ShouldThrowInvalidProductDataException() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        for (int i = 1; i <= 11; i++) {  // Add 11 fields (limit is 10)
            additionalFields.put("field" + i, "value" + i);
        }

        ProductRequest requestWithTooManyFields = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                additionalFields
        );

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(requestWithTooManyFields))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessageContaining("Too many additional fields. Maximum allowed is 10 additional fields");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should reject product creation with invalid field names")
    void createProduct_WithInvalidFieldNames_ShouldThrowInvalidProductDataException() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("123invalid", "value");  // Field name starts with number

        ProductRequest requestWithInvalidFieldName = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                additionalFields
        );

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(requestWithInvalidFieldName))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessageContaining("Additional field name '123invalid' is invalid");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should reject product creation with null additional field values")
    void createProduct_WithNullAdditionalFieldValues_ShouldThrowInvalidProductDataException() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("nullField", null);

        ProductRequest requestWithNullValue = new ProductRequest(
                "Test Product",
                "Test Description",
                "TEST-SKU-001",
                new BigDecimal("99.99"),
                10,
                "http://example.com/picture.jpg",
                additionalFields
        );

        // When & Then
        assertThatThrownBy(() -> productService.createProduct(requestWithNullValue))
                .isInstanceOf(InvalidProductDataException.class)
                .hasMessageContaining("Additional field 'nullField' cannot have a null value");

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should update product with additional fields successfully")
    void updateProduct_WithAdditionalFields_ShouldReturnUpdatedProductResponseWithAdditionalFields() {
        // Given
        Map<String, Object> additionalFields = new HashMap<>();
        additionalFields.put("category", "toys");
        additionalFields.put("material", "plastic");

        ProductRequest updateRequestWithAdditionalFields = new ProductRequest(
                "Updated Product",
                "Updated Description",
                "UPDATED-SKU-001",
                new BigDecimal("199.99"),
                20,
                "http://example.com/updated.jpg",
                additionalFields
        );

        Product updatedProductWithAdditionalFields = Product.builder()
                .id("1")
                .name("Updated Product")
                .description("Updated Description")
                .skuCode("UPDATED-SKU-001")
                .price(new BigDecimal("199.99"))
                .quantity(20)
                .pictureUrl("http://example.com/updated.jpg")
                .additionalFields(additionalFields)
                .build();

        when(productRepository.findById("1")).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProductWithAdditionalFields);

        // When
        ProductResponse result = productService.updateProduct("1", updateRequestWithAdditionalFields);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Updated Product");
        assertThat(result.getAdditionalFields()).isNotNull();
        assertThat(result.getAdditionalFields().get("category")).isEqualTo("toys");
        assertThat(result.getAdditionalFields().get("material")).isEqualTo("plastic");

        verify(productRepository).findById("1");
        verify(productRepository).save(any(Product.class));
    }
}