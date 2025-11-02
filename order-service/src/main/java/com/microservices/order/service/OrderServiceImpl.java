package com.microservices.order.service;

import com.microservices.order.client.AccountClient;
import com.microservices.order.client.ProductClient;
import com.microservices.order.dto.ProductAvailabilityResponse;
import com.microservices.order.dto.ProductDetailsResponse;
import com.microservices.common.events.OrderPlacedEvent;
import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.order.dto.OrderRequest;
import com.microservices.order.entity.Order;
import com.microservices.order.entity.OrderKey;
import com.microservices.order.exception.AccountServiceException;
import com.microservices.order.exception.InsufficientStockException;
import com.microservices.order.exception.ProductServiceException;
import com.microservices.order.mapper.OrderMapper;
import com.microservices.order.respository.OrderRepository;
import com.microservices.order.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    
    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final AccountClient accountClient;
    private final KafkaProducerService kafkaProducerService;
    private final OrderMapper orderMapper;
    private final JwtUtil jwtUtil;

    public OrderServiceImpl(OrderRepository orderRepository, ProductClient productClient, AccountClient accountClient, KafkaProducerService kafkaProducerService, OrderMapper orderMapper, JwtUtil jwtUtil) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.accountClient = accountClient;
        this.kafkaProducerService = kafkaProducerService;
        this.orderMapper = orderMapper;
        this.jwtUtil = jwtUtil;
    }

    
    private String getCurrentJwtToken() {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = attr.getRequest();
        
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("JWT token not found in Authorization header");
        }
        
        return authHeader.substring(7); // Remove "Bearer " prefix
    }
    
     
    private String getCurrentUserEmail() {
        try {
            String token = getCurrentJwtToken();
            
            // Validate token first
            if (!jwtUtil.validateToken(token)) {
                throw new RuntimeException("Invalid or expired JWT token");
            }
            
            // Extract email from token
            String email = jwtUtil.extractEmail(token);
            if (email == null || email.trim().isEmpty()) {
                throw new RuntimeException("Email not found in JWT token");
            }
            
            log.debug("Successfully extracted email from token: {}", email);
            return email;
        } catch (Exception e) {
            log.error("Failed to extract email from JWT token", e);
            throw new RuntimeException("Failed to extract email from JWT token: " + e.getMessage(), e);
        }
    }
    
    private Long getCurrentUserId() {
        String userEmail = getCurrentUserEmail();
        
        // Input validation
        if (userEmail == null || userEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("User email cannot be null or empty");
        }
        
        try {
            Long userId = accountClient.getUserIdByEmail(userEmail);
            if (userId == null) {
                throw new AccountServiceException("User not found with email: " + userEmail);
            }
            return userId;
        } catch (AccountServiceException e) {
            // Re-throw account service specific exceptions
            throw e;
        } catch (Exception e) {
            log.error("Failed to get user ID for email: {}", userEmail, e);
            throw new AccountServiceException("Failed to get user information for email: " + userEmail, e);
        }
    }
    



    // New automatic JWT extraction methods
    @Override
    public Slice<Order> getOrderByUser(int pageSize, int page) {
        // Automatically get current user ID from JWT token in request context
        Long userId = getCurrentUserId();
        
        Pageable pageable = CassandraPageRequest.first(pageSize);
        Slice<Order> slice = orderRepository.findByOrderKeyUserId(userId, pageable);
        
        // Navigate to the requested page
        int current = 0;
        while (current < page && slice.hasNext()) {
            slice = orderRepository.findByOrderKeyUserId(userId, slice.nextPageable());
            current++;
        }
        
        return slice;
    }



    @Override
    public Order getOrderById(String orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        // Automatically get current user ID from JWT token in request context
        Long userId = getCurrentUserId();
        return orderRepository.findById(new OrderKey(userId, orderId))
                .orElseThrow(() -> new RuntimeException(
                        "Order not found with User ID: " + userId + " and Order ID: " + orderId
                ));
    }

    
    @Override
    public void deleteOrder(String orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        // Automatically get current user ID from JWT token in request context
        Long userId = getCurrentUserId();
        
        // Find order by composite key
        Order orderToDelete = orderRepository.findById(new OrderKey(userId, orderId))
                .orElseThrow(() -> new RuntimeException(
                        "Order not found with User ID: " + userId + " and Order ID: " + orderId
                ));
        
        // Delete the order using its primary key (userId and orderTime)
        orderRepository.delete(orderToDelete);
        
        // Create and publish order cancelled event to Kafka
        createAndPublishOrderCancelledEvent(orderToDelete);
        
        log.info("Order deleted successfully. Order ID: {}, SKU: {}, Quantity: {}", 
                orderToDelete.getId(), orderToDelete.getSkuCode(), orderToDelete.getQuantity());
    }

    @Override
    public Order placeOrder(OrderRequest orderRequest) {
        // Automatically get current user info from JWT token in request context
        String userEmail = getCurrentUserEmail();
        Long userId = getCurrentUserId();
        
        log.info("Start -- Placing order for SKU: {}, quantity: {}, user: {}", orderRequest.getSkuCode(), orderRequest.getQuantity(), userEmail);
        
        try {
            
            // Get product details including price
            ProductDetailsResponse productDetails = productClient.getProductBySkuCode(orderRequest.getSkuCode());
            log.info("Product details retrieved for SKU: {}, price: {}", orderRequest.getSkuCode(), productDetails.getPrice());
            
            // Check product availability
            ProductAvailabilityResponse availabilityResponse = productClient.checkProductAvailability(orderRequest.getSkuCode(), orderRequest.getQuantity());
            
            if (!availabilityResponse.getAvailable()) {
                log.error("Order placement failed - Insufficient stock for SKU: {}. Required: {}", 
                        orderRequest.getSkuCode(), orderRequest.getQuantity());
                throw new InsufficientStockException("Insufficient stock for SKU: " + orderRequest.getSkuCode() + 
                        ". Required: " + orderRequest.getQuantity());
            }
            
            log.info("Product availability check passed for SKU: {}. Required: {}", 
                    orderRequest.getSkuCode(), orderRequest.getQuantity());
            
            // Create order entity using mapper
            Order order = orderMapper.toEntity(orderRequest);
            if (order == null) {
                throw new IllegalArgumentException("Order cannot be null");
            }
            order.setId(UUID.randomUUID().toString());
            order.setPrice(productDetails.getPrice()); // Set price from product service
            order.setUserId(userId); // Set the user ID from email
            
            // Validate and save the order
            validateOrder(order);
            Order savedOrder = orderRepository.save(order);
            
            // Create and publish order placed event to Kafka
            createAndPublishOrderEvent(savedOrder);
            
            log.info("End -- Order placed successfully. Order ID: {}, SKU: {}, Quantity: {}, Price: {}, User: {}", 
                    savedOrder.getId(), savedOrder.getSkuCode(), savedOrder.getQuantity(), savedOrder.getPrice(), userEmail);
            
            return savedOrder;
        } catch (InsufficientStockException e) {
            throw e; // Re-throw custom exception
        } catch (ProductServiceException e) {
            throw e; // Re-throw product service exception
        } catch (Exception e) {
            log.error("Error communicating with product service for SKU: {}", orderRequest.getSkuCode(), e);
            throw new ProductServiceException("Unable to retrieve product information for SKU: " + orderRequest.getSkuCode(), e);
        }
    }

    /**
     * Create and publish order placed event to Kafka
     * @param order the order that was placed
     */
    private void createAndPublishOrderEvent(Order order) {
        try {
            // Convert Instant to LocalDateTime for the event
            LocalDateTime orderDateTime = order.getOrderTime() != null ? 
                LocalDateTime.ofInstant(order.getOrderTime(), java.time.ZoneId.systemDefault()) : null;
            
            OrderPlacedEvent event = new OrderPlacedEvent(
                order.getId(),
                order.getSkuCode(),
                order.getPrice(),
                order.getQuantity(),
                orderDateTime,
                order.getUserId()
            );
            
            kafkaProducerService.publishOrderPlacedEvent(event);
            log.info("Order placed event published successfully for order ID: {}", order.getId());
        } catch (Exception e) {
            String orderIdForLog = (order != null ? order.getId() : "null");
            log.error("Failed to publish order placed event for order ID: {}", orderIdForLog, e);
            // Don't throw exception to avoid affecting the order placement process
        }
    }

    /**
     * Create and publish order cancelled event to Kafka
     * @param order the order that was cancelled
     */
    private void createAndPublishOrderCancelledEvent(Order order) {
        try {
            // Convert Instant to LocalDateTime for the event
            LocalDateTime orderDateTime = order.getOrderTime() != null ? 
                LocalDateTime.ofInstant(order.getOrderTime(), java.time.ZoneId.systemDefault()) : null;
            
            OrderCancelledEvent event = new OrderCancelledEvent(
                order.getId(),
                order.getSkuCode(),
                order.getPrice(),
                order.getQuantity(),
                orderDateTime,
                LocalDateTime.now(),
                order.getUserId()
            );
            
            kafkaProducerService.publishOrderCancelledEvent(event);
            log.info("Order cancelled event published successfully for order ID: {}", order.getId());
        } catch (Exception e) {
            String orderIdForLog = (order != null ? order.getId() : "null");
            log.error("Failed to publish order cancelled event for order ID: {}", orderIdForLog, e);
            // Don't throw exception to avoid affecting the order deletion process
        }
    }

    /**
     * Validate order data
     * @param order the order to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        
        if (order.getId() == null || order.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        
        if (order.getSkuCode() == null || order.getSkuCode().trim().isEmpty()) {
            throw new IllegalArgumentException("SKU code cannot be null or empty");
        }
        
        if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        if (order.getOrderTime() == null) {
            throw new IllegalArgumentException("Order time cannot be null");
        }
    }


} 