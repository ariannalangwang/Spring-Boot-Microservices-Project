package com.microservices.order.service;

import com.microservices.common.events.OrderPlacedEvent;
import com.microservices.common.events.OrderCancelledEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, Object> orderEventKafkaTemplate;

    @Value("${kafka.topic.order-events}")
    private String orderEventsTopic;

    public KafkaProducerService(KafkaTemplate<String, Object> orderEventKafkaTemplate) {
        this.orderEventKafkaTemplate = orderEventKafkaTemplate;
    }

    /**
     * Publish order placed event to Kafka topic
     * @param orderPlacedEvent the event to publish
     */
    public void publishOrderPlacedEvent(OrderPlacedEvent orderPlacedEvent) {
        String key = orderPlacedEvent.getOrderId();
        log.info("Publishing order placed event to topic '{}' with key '{}': {}", orderEventsTopic, key, orderPlacedEvent);
        
        CompletableFuture<SendResult<String, Object>> future = orderEventKafkaTemplate.send(orderEventsTopic, key, orderPlacedEvent);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Order placed event sent successfully to topic '{}' with key: {}, partition: {}, offset: {}", 
                        orderEventsTopic, 
                        result.getProducerRecord().key(), 
                        result.getRecordMetadata().partition(), 
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send order placed event to topic '{}' with key '{}': {}", 
                        orderEventsTopic, key, ex.getMessage(), ex);
            }
        });
    }

    /**
     * Publish order cancelled event to Kafka topic
     * @param orderCancelledEvent the event to publish
     */
    public void publishOrderCancelledEvent(OrderCancelledEvent orderCancelledEvent) {
        String key = orderCancelledEvent.getOrderId();
        log.info("Publishing order cancelled event to topic '{}' with key '{}': {}", orderEventsTopic, key, orderCancelledEvent);
        
        CompletableFuture<SendResult<String, Object>> future = orderEventKafkaTemplate.send(orderEventsTopic, key, orderCancelledEvent);
        
        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Order cancelled event sent successfully to topic '{}' with key: {}, partition: {}, offset: {}", 
                        orderEventsTopic, 
                        result.getProducerRecord().key(), 
                        result.getRecordMetadata().partition(), 
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send order cancelled event to topic '{}' with key '{}': {}", 
                        orderEventsTopic, key, ex.getMessage(), ex);
            }
        });
    }
}
