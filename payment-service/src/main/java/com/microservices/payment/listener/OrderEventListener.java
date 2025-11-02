package com.microservices.payment.listener;

import com.microservices.payment.dto.PaymentDto;
import com.microservices.common.events.OrderCancelledEvent;
import com.microservices.common.events.OrderPlacedEvent;
import com.microservices.payment.exception.InvalidPaymentDataException;
import com.microservices.payment.exception.KafkaProcessingException;
import com.microservices.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final PaymentService paymentService;

    public OrderEventListener(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // AT-LEAST-ONCE
    @KafkaListener(topics = "${kafka.topic.order-events}", containerFactory = "orderPlacedKafkaListenerContainerFactory")
    public void handleOrderPlaced(OrderPlacedEvent event, 
                                @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                Acknowledgment acknowledgment) {
        log.info("Received OrderPlacedEvent: {}", event);

        try {
            // Validate the event data
            validateOrderPlacedEvent(event);

            BigDecimal amount = event.getPrice() != null && event.getQuantity() != null
                    ? event.getPrice().multiply(BigDecimal.valueOf(event.getQuantity()))
                    : event.getPrice();

            PaymentDto paymentDto = new PaymentDto(event.getOrderId(), event.getUserId(), amount);
            PaymentDto submitted = paymentService.submitPayment(paymentDto);
            log.info("Payment submitted for orderId={} with paymentId={}", event.getOrderId(), submitted.getId());
            
            // Only acknowledge after successful processing
            acknowledgment.acknowledge();
            
        } catch (InvalidPaymentDataException ex) {
            log.error("Invalid data in OrderPlacedEvent: {}", ex.getMessage(), ex);
            // For invalid data, we acknowledge to avoid reprocessing the same bad message
            acknowledgment.acknowledge();
            throw new KafkaProcessingException(topic, "OrderPlacedEvent", 
                "Invalid event data: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("Failed to process OrderPlacedEvent for orderId={}: {}", event.getOrderId(), ex.getMessage(), ex);
            // Don't acknowledge on unexpected errors - message will be retried
            throw new KafkaProcessingException(topic, "OrderPlacedEvent", 
                "Failed to process order placed event", ex);
        }
    }

    // AT-LEAST-ONCE
    @KafkaListener(topics = "${kafka.topic.order-events}", containerFactory = "orderCancelledKafkaListenerContainerFactory")
    public void handleOrderCancelled(OrderCancelledEvent event, 
                                   @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                   Acknowledgment acknowledgment) {
        log.info("Received OrderCancelledEvent: {}", event);

        try {
            // Validate the event data
            validateOrderCancelledEvent(event);

            paymentService.reversePayment(event.getUserId(), event.getOrderId());
            log.info("Payment reversed for userId={}, orderId={}", event.getUserId(), event.getOrderId());
            
            // Only acknowledge after successful processing
            acknowledgment.acknowledge();
            
        } catch (InvalidPaymentDataException ex) {
            log.error("Invalid data in OrderCancelledEvent: {}", ex.getMessage(), ex);
            // For invalid data, we acknowledge to avoid reprocessing the same bad message
            acknowledgment.acknowledge();
            throw new KafkaProcessingException(topic, "OrderCancelledEvent", 
                "Invalid event data: " + ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("Failed to process OrderCancelledEvent for orderId={}: {}", event.getOrderId(), ex.getMessage(), ex);
            // Don't acknowledge on unexpected errors - message will be retried
            throw new KafkaProcessingException(topic, "OrderCancelledEvent", 
                "Failed to process order cancelled event", ex);
        }
    }

    // Validation helper methods
    private void validateOrderPlacedEvent(OrderPlacedEvent event) {
        if (event == null) {
            throw new InvalidPaymentDataException("OrderPlacedEvent cannot be null");
        }
        if (event.getOrderId() == null || event.getOrderId().trim().isEmpty()) {
            throw new InvalidPaymentDataException("orderId", event.getOrderId(), "Order ID cannot be null or empty");
        }
        if (event.getUserId() == null || event.getUserId() <= 0) {
            throw new InvalidPaymentDataException("userId", event.getUserId(), "User ID must be a positive number");
        }
        if (event.getPrice() == null || event.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentDataException("price", event.getPrice(), "Price must be positive");
        }
        if (event.getQuantity() != null && event.getQuantity() <= 0) {
            throw new InvalidPaymentDataException("quantity", event.getQuantity(), "Quantity must be positive");
        }
    }

    private void validateOrderCancelledEvent(OrderCancelledEvent event) {
        if (event == null) {
            throw new InvalidPaymentDataException("OrderCancelledEvent cannot be null");
        }
        if (event.getOrderId() == null || event.getOrderId().trim().isEmpty()) {
            throw new InvalidPaymentDataException("orderId", event.getOrderId(), "Order ID cannot be null or empty");
        }
        if (event.getUserId() == null || event.getUserId() <= 0) {
            throw new InvalidPaymentDataException("userId", event.getUserId(), "User ID must be a positive number");
        }
    }
}


