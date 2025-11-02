package com.microservices.order.service;

import com.microservices.order.client.AccountClient;
import com.microservices.order.client.ProductClient;
import com.microservices.order.dto.OrderRequest;
import com.microservices.order.dto.ProductAvailabilityResponse;
import com.microservices.order.dto.ProductDetailsResponse;
import com.microservices.order.entity.Order;
import com.microservices.order.entity.OrderKey;
import com.microservices.order.exception.InsufficientStockException;
import com.microservices.order.exception.ProductServiceException;
import com.microservices.order.mapper.OrderMapper;
import com.microservices.order.respository.OrderRepository;
import com.microservices.order.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl Tests")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private ProductClient productClient;
    
    @Mock(lenient = true)
    private AccountClient accountClient;
    
    @Mock
    private KafkaProducerService kafkaProducerService;
    
    @Mock
    private OrderMapper orderMapper;
    
    @Mock(lenient = true)
    private JwtUtil jwtUtil;
    
    @InjectMocks
    private OrderServiceImpl orderService;
    
    private Order testOrder;
    private OrderRequest testOrderRequest;
    private OrderKey testOrderKey;
    private ProductAvailabilityResponse availabilityResponse;
    private ProductDetailsResponse productDetailsResponse;
    
    private final Long TEST_USER_ID = 1L;
    private final String TEST_ORDER_ID = "order-123";
    private final String TEST_SKU_CODE = "SKU-001";
    private final BigDecimal TEST_PRICE = new BigDecimal("99.99");
    private final Integer TEST_QUANTITY = 2;
    
    @BeforeEach
    void setUp() {
        testOrderKey = new OrderKey(TEST_USER_ID, TEST_ORDER_ID);
        
        testOrder = new Order();
        testOrder.setOrderKey(testOrderKey);
        testOrder.setSkuCode(TEST_SKU_CODE);
        testOrder.setPrice(TEST_PRICE);
        testOrder.setQuantity(TEST_QUANTITY);
        testOrder.setOrderTime(Instant.now());
        
        testOrderRequest = new OrderRequest(TEST_SKU_CODE, TEST_QUANTITY);
        
        availabilityResponse = new ProductAvailabilityResponse();
        availabilityResponse.setAvailable(true);
        
        productDetailsResponse = new ProductDetailsResponse();
        productDetailsResponse.setId("product-id-123");
        productDetailsResponse.setName("Test Product");
        productDetailsResponse.setDescription("Test Product Description");
        productDetailsResponse.setSkuCode(TEST_SKU_CODE);
        productDetailsResponse.setPrice(TEST_PRICE);
        productDetailsResponse.setQuantity(10);
        productDetailsResponse.setPictureUrl("test-url");
    }

    @AfterEach
    void tearDown() {
        // Clean up request context to avoid test interference
        RequestContextHolder.resetRequestAttributes();
    }

    private void setupJwtMocks() {
        // Mock HTTP request context for JWT token extraction
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer fake-jwt-token");
        ServletRequestAttributes attrs = new ServletRequestAttributes(request);
        RequestContextHolder.setRequestAttributes(attrs);
        
        // Mock JWT token extraction
        when(jwtUtil.validateToken("fake-jwt-token")).thenReturn(true);
        when(jwtUtil.extractEmail("fake-jwt-token")).thenReturn("test@example.com");
        when(accountClient.getUserIdByEmail("test@example.com")).thenReturn(TEST_USER_ID);
    }

    @Test
    @DisplayName("Should return paginated orders for current user")
    void getOrderByUser_WithValidPagination_ShouldReturnPaginatedOrders() {
        // Given
        setupJwtMocks();
        int pageSize = 10;
        int page = 0;
        Slice<Order> mockSlice = new SliceImpl<>(List.of(testOrder));
        
        when(orderRepository.findByOrderKeyUserId(eq(TEST_USER_ID), any()))
                .thenReturn(mockSlice);
        
        // When
        Slice<Order> result = orderService.getOrderByUser(pageSize, page);
        
        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0)).isEqualTo(testOrder);
        verify(orderRepository).findByOrderKeyUserId(eq(TEST_USER_ID), any());
    }

    @Test
    @DisplayName("Should return empty page when no orders found")
    void getOrderByUser_WithNoOrdersFound_ShouldReturnEmptyPage() {
        // Given
        setupJwtMocks();
        int pageSize = 10;
        int page = 0;
        Slice<Order> emptySlice = new SliceImpl<>(Collections.emptyList());
        
        when(orderRepository.findByOrderKeyUserId(eq(TEST_USER_ID), any()))
                .thenReturn(emptySlice);
        
        // When
        Slice<Order> result = orderService.getOrderByUser(pageSize, page);
        
        // Then
        assertThat(result.getContent()).isEmpty();
        verify(orderRepository).findByOrderKeyUserId(eq(TEST_USER_ID), any());
    }
    
    @Test
    @DisplayName("Should handle multiple pages correctly")
    void getOrderByUser_WithMultiplePages_ShouldHandleCorrectly() {
        // Given
        setupJwtMocks();
        int pageSize = 10;
        int page = 2;
        @SuppressWarnings("unchecked")
        Slice<Order> firstPage = mock(Slice.class);
        @SuppressWarnings("unchecked")
        Slice<Order> secondPage = mock(Slice.class);
        Slice<Order> thirdPage = new SliceImpl<>(List.of(testOrder));
        
        when(firstPage.hasNext()).thenReturn(true);
        when(firstPage.nextPageable()).thenReturn(CassandraPageRequest.first(pageSize));
        when(secondPage.hasNext()).thenReturn(true);
        when(secondPage.nextPageable()).thenReturn(CassandraPageRequest.first(pageSize));
        
        when(orderRepository.findByOrderKeyUserId(eq(TEST_USER_ID), any()))
                .thenReturn(firstPage)
                .thenReturn(secondPage)
                .thenReturn(thirdPage);
        
        // When
        Slice<Order> result = orderService.getOrderByUser(pageSize, page);
        
        // Then
        assertThat(result).isEqualTo(thirdPage);
        verify(orderRepository, times(3)).findByOrderKeyUserId(eq(TEST_USER_ID), any());
    }

    @Test
    @DisplayName("Should return order when found by order ID for current user")
    void getOrderById_WithExistingOrder_ShouldReturnOrder() {
        // Given
        setupJwtMocks();
        when(orderRepository.findById(testOrderKey)).thenReturn(Optional.of(testOrder));
        
        // When
        Order result = orderService.getOrderById(TEST_ORDER_ID);
        
        // Then
        assertThat(result).isEqualTo(testOrder);
        verify(orderRepository).findById(testOrderKey);
    }
    
    @Test
    @DisplayName("Should throw RuntimeException when order not found")
    void getOrderById_WithNonExistingOrder_ShouldThrowRuntimeException() {
        // Given
        setupJwtMocks();
        when(orderRepository.findById(testOrderKey)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> orderService.getOrderById(TEST_ORDER_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Order not found with User ID: " + TEST_USER_ID + " and Order ID: " + TEST_ORDER_ID);
        
        verify(orderRepository).findById(testOrderKey);
    }
    
    @Test
    @DisplayName("Should throw IllegalArgumentException for null order ID")
    void getOrderById_WithNullOrderId_ShouldThrowIllegalArgumentException() {
        // Given
        setupJwtMocks();
        
        // When & Then
        assertThatThrownBy(() -> orderService.getOrderById(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order ID cannot be null");

        verify(orderRepository, never()).findById(any());
    }

    @Test
    @DisplayName("Should delete order successfully and publish cancelled event")
    void deleteOrder_WithExistingOrder_ShouldDeleteSuccessfullyAndPublishEvent() {
        // Given
        setupJwtMocks();
        when(orderRepository.findById(testOrderKey)).thenReturn(Optional.of(testOrder));
        
        // When
        orderService.deleteOrder(TEST_ORDER_ID);
        
        // Then
        verify(orderRepository).findById(testOrderKey);
        verify(orderRepository).delete(testOrder);
        verify(kafkaProducerService).publishOrderCancelledEvent(any());
    }
    
    @Test
    @DisplayName("Should throw RuntimeException when order to delete not found")
    void deleteOrder_WithNonExistingOrder_ShouldThrowRuntimeException() {
        // Given
        setupJwtMocks();
        when(orderRepository.findById(testOrderKey)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> orderService.deleteOrder(TEST_ORDER_ID))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Order not found with User ID: " + TEST_USER_ID + " and Order ID: " + TEST_ORDER_ID);
        
        verify(orderRepository).findById(testOrderKey);
        verify(orderRepository, never()).delete(any());
        verify(kafkaProducerService, never()).publishOrderCancelledEvent(any());
    }
    
    @Test
    @DisplayName("Should throw IllegalArgumentException for null order ID when deleting")
    void deleteOrder_WithNullOrderId_ShouldThrowIllegalArgumentException() {
        // Given
        setupJwtMocks();
        
        // When & Then
        assertThatThrownBy(() -> orderService.deleteOrder(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order ID cannot be null");

        verify(orderRepository, never()).findById(any());
        verify(orderRepository, never()).delete(any());
        verify(kafkaProducerService, never()).publishOrderCancelledEvent(any());
    }
    
    @Test
    @DisplayName("Should not fail if Kafka event publishing fails during deletion")
    void deleteOrder_WithKafkaFailure_ShouldNotFail() {
        // Given
        setupJwtMocks();
        when(orderRepository.findById(testOrderKey)).thenReturn(Optional.of(testOrder));
        doThrow(new RuntimeException("Kafka error")).when(kafkaProducerService).publishOrderCancelledEvent(any());
        
        // When & Then - should not throw exception
        orderService.deleteOrder(TEST_ORDER_ID);
        
        verify(orderRepository).findById(testOrderKey);
        verify(orderRepository).delete(testOrder);
        verify(kafkaProducerService).publishOrderCancelledEvent(any());
    }

    @Test
    @DisplayName("Should place order successfully when product is available")
    void placeOrder_WithAvailableProduct_ShouldPlaceOrderSuccessfully() {
        // Given
        setupJwtMocks();
        when(productClient.getProductBySkuCode(TEST_SKU_CODE))
                .thenReturn(productDetailsResponse);
        when(productClient.checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY))
                .thenReturn(availabilityResponse);
        when(orderMapper.toEntity(testOrderRequest)).thenReturn(testOrder);
        when(orderRepository.save(testOrder)).thenReturn(testOrder);
        
        // When
        Order result = orderService.placeOrder(testOrderRequest);
        
        // Then
        assertThat(result).isEqualTo(testOrder);
        assertThat(result.getId()).isNotNull(); // UUID should be set
        assertThat(result.getPrice()).isEqualTo(TEST_PRICE); // Price should be set from product service
        
        verify(productClient).getProductBySkuCode(TEST_SKU_CODE);
        verify(productClient).checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY);
        verify(orderMapper).toEntity(testOrderRequest);
        verify(orderRepository).save(testOrder);
        verify(kafkaProducerService).publishOrderPlacedEvent(any());
    }
    
    @Test
    @DisplayName("Should throw InsufficientStockException when product not available")
    void placeOrder_WithUnavailableProduct_ShouldThrowInsufficientStockException() {
        // Given
        setupJwtMocks();
        when(productClient.getProductBySkuCode(TEST_SKU_CODE))
                .thenReturn(productDetailsResponse);
        ProductAvailabilityResponse unavailableResponse = new ProductAvailabilityResponse();
        unavailableResponse.setAvailable(false);
        when(productClient.checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY))
                .thenReturn(unavailableResponse);
        
        // When & Then
        assertThatThrownBy(() -> orderService.placeOrder(testOrderRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock for SKU: " + TEST_SKU_CODE);
        
        verify(productClient).getProductBySkuCode(TEST_SKU_CODE);
        verify(productClient).checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY);
        verify(orderMapper, never()).toEntity(any());
        verify(orderRepository, never()).save(any());
        verify(kafkaProducerService, never()).publishOrderPlacedEvent(any());
    }
    
    @Test
    @DisplayName("Should throw ProductServiceException when product client fails")
    void placeOrder_WithProductClientFailure_ShouldThrowProductServiceException() {
        // Given
        setupJwtMocks();
        when(productClient.getProductBySkuCode(TEST_SKU_CODE))
                .thenThrow(new RuntimeException("Product service error"));
        
        // When & Then
        assertThatThrownBy(() -> orderService.placeOrder(testOrderRequest))
                .isInstanceOf(ProductServiceException.class)
                .hasMessageContaining("Unable to retrieve product information for SKU: " + TEST_SKU_CODE);
        
        verify(productClient).getProductBySkuCode(TEST_SKU_CODE);
        verify(productClient, never()).checkProductAvailability(anyString(), anyInt());
        verify(orderMapper, never()).toEntity(any());
        verify(orderRepository, never()).save(any());
        verify(kafkaProducerService, never()).publishOrderPlacedEvent(any());
    }
    
    @Test
    @DisplayName("Should not fail if Kafka event publishing fails during order placement")
    void placeOrder_WithKafkaFailure_ShouldNotFail() {
        // Given
        setupJwtMocks();
        when(productClient.getProductBySkuCode(TEST_SKU_CODE))
                .thenReturn(productDetailsResponse);
        when(productClient.checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY))
                .thenReturn(availabilityResponse);
        when(orderMapper.toEntity(testOrderRequest)).thenReturn(testOrder);
        when(orderRepository.save(testOrder)).thenReturn(testOrder);
        doThrow(new RuntimeException("Kafka error")).when(kafkaProducerService).publishOrderPlacedEvent(any());
        
        // When
        Order result = orderService.placeOrder(testOrderRequest);
        
        // Then
        assertThat(result).isEqualTo(testOrder);
        
        verify(productClient).getProductBySkuCode(TEST_SKU_CODE);
        verify(productClient).checkProductAvailability(TEST_SKU_CODE, TEST_QUANTITY);
        verify(orderMapper).toEntity(testOrderRequest);
        verify(orderRepository).save(testOrder);
        verify(kafkaProducerService).publishOrderPlacedEvent(any());
    }
}