package com.microservices.order.service;

import com.microservices.order.dto.OrderRequest;
import com.microservices.order.entity.Order;
import org.springframework.data.domain.Slice;

public interface OrderService {
    

    
    /**
     * Get paginated orders for the current user (automatically extracts from JWT token in request context)
     * @param pageSize number of rows per page
     * @param page zero-based page index
     * @return slice of orders for the current user
     */
    Slice<Order> getOrderByUser(int pageSize, int page);
    
    /**
     * Get order by ID for the current user (automatically extracts from JWT token in request context)
     * @param orderId the order ID
     * @return the order if found
     */
    Order getOrderById(String orderId);
    
    /**
     * Delete order by ID for the current user (automatically extracts from JWT token in request context)
     * @param orderId the order ID
     */
    void deleteOrder(String orderId);
    
    /**
     * Place an order for the current user (automatically extracts from JWT token in request context)
     * @param orderRequest the order request
     * @return the created order
     */
    Order placeOrder(OrderRequest orderRequest);


    

} 