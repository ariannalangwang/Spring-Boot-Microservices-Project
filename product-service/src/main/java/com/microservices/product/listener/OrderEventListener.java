package com.microservices.product.listener;

import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderPlacedEvent;
import com.microservices.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final ProductService productService;

    public OrderEventListener(ProductService productService) {
        this.productService = productService;
    }

    @KafkaListener(topics = "${kafka.topic.order-events}", containerFactory = "orderPlacedKafkaListenerContainerFactory")
    public void handleOrderPlaced(OrderPlacedEvent event, Acknowledgment acknowledgment) {
        log.info("Received OrderPlacedEvent: {}", event);
        
        try {
            // Reduce product quantity when order is placed
            productService.reduceProductQuantity(event.getSkuCode(), event.getQuantity());
            log.info("Successfully reduced inventory for skuCode: {}, quantity: {}", 
                    event.getSkuCode(), event.getQuantity());
            acknowledgment.acknowledge();
        } catch (OptimisticLockingFailureException e) {
            log.error("Optimistic locking failure after retries for OrderPlacedEvent - skuCode: {}, quantity: {}. This indicates high concurrency.", 
                     event.getSkuCode(), event.getQuantity());
            // Don't acknowledge - let Kafka retry the message
            // In production, consider dead letter queue after certain number of attempts
        } catch (Exception e) {
            log.error("Failed to process OrderPlacedEvent for skuCode: {}, quantity: {}. Error: {}", 
                     event.getSkuCode(), event.getQuantity(), e.getMessage());
            // In a production system, implement dead letter queue or retry logic.
            // For now, we'll acknowledge to prevent infinite reprocessing.
            acknowledgment.acknowledge();
        }
    }

    @KafkaListener(topics = "${kafka.topic.order-events}", containerFactory = "orderCancelledKafkaListenerContainerFactory")
    public void handleOrderCancelled(OrderCancelledEvent event, Acknowledgment acknowledgment) {
        log.info("Received OrderCancelledEvent: {}", event);
        
        try {
            // Increase product quantity when order is cancelled
            productService.increaseProductQuantity(event.getSkuCode(), event.getQuantity());
            log.info("Successfully restored inventory for skuCode: {}, quantity: {}", 
                    event.getSkuCode(), event.getQuantity());
            acknowledgment.acknowledge();
        } catch (OptimisticLockingFailureException e) {
            log.error("Optimistic locking failure after retries for OrderCancelledEvent - skuCode: {}, quantity: {}. This indicates high concurrency.", 
                     event.getSkuCode(), event.getQuantity());
            // Don't acknowledge - let Kafka retry the message
            // In production, consider dead letter queue after certain number of attempts
        } catch (Exception e) {
            log.error("Failed to process OrderCancelledEvent for skuCode: {}, quantity: {}. Error: {}", 
                     event.getSkuCode(), event.getQuantity(), e.getMessage());
            // In a production system, implement dead letter queue or retry logic.
            // For now, we'll acknowledge to prevent infinite reprocessing.
            acknowledgment.acknowledge();
        }
    }
}
