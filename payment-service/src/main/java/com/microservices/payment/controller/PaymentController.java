package com.microservices.payment.controller;

import com.microservices.payment.dto.PagedPaymentResponse;
import com.microservices.payment.dto.PaymentSubmissionResponse;
import com.microservices.payment.exception.PaymentNotFoundException;
import com.microservices.payment.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> healthStatus = new HashMap<>();
        healthStatus.put("status", "UP");
        healthStatus.put("service", "payment-service");
        healthStatus.put("timestamp", LocalDateTime.now().toString());
        return ResponseEntity.ok(healthStatus);
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<PagedPaymentResponse> getPaymentsByUserId(
            @PathVariable Long userId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        logger.info("Fetching payments for userId: {}, page: {}, size: {}", userId, page, size);
        PagedPaymentResponse response = paymentService.getPaymentsByUserId(userId, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users/{userId}/orders/{orderId}")
    public ResponseEntity<PaymentSubmissionResponse> getPaymentByOrderId(@PathVariable("userId") Long userId, @PathVariable String orderId) {
        logger.info("Checking payment status for userId={}, order ID: {}", userId, orderId);
        return paymentService.getPaymentByUserIdAndOrderId(userId, orderId)
                .map(paymentDto -> {
                    String message = String.format("Payment for userId=%d, order id %s has been made.", userId, orderId);
                    return ResponseEntity.ok(new PaymentSubmissionResponse(message, paymentDto));
                })
                .orElseThrow(() -> new PaymentNotFoundException(userId, orderId));
    }

}

