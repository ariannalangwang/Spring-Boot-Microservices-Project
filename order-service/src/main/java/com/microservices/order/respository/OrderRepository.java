package com.microservices.order.respository;

import com.microservices.order.entity.Order;
import com.microservices.order.entity.OrderKey;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends CassandraRepository<Order, OrderKey> {
    
    /**
     * Find orders by user ID from the base table
     */
    @Query("SELECT * FROM orders_by_user_id WHERE user_id = :userId")
    List<Order> findByOrderKeyUserId(@Param("userId") Long userId);

    @Query("SELECT * FROM orders_by_user_id WHERE user_id = :userId")
    Slice<Order> findByOrderKeyUserId(@Param("userId") Long userId, Pageable pageable);
    
     
}