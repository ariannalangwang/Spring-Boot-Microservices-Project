package com.microservices.payment.exception;

public class PaymentNotFoundException extends RuntimeException {

    private final Long userId;
    private final String orderId;

    public PaymentNotFoundException(String message) {
        super(message);
        this.userId = null;
        this.orderId = null;
    }

    public PaymentNotFoundException(Long userId, String orderId) {
        super(String.format("Payment not found for userId=%d and orderId=%s", userId, orderId));
        this.userId = userId;
        this.orderId = orderId;
    }

    public PaymentNotFoundException(String message, Throwable cause) {
        super(message, cause);
        this.userId = null;
        this.orderId = null;
    }

    public Long getUserId() {
        return userId;
    }

    public String getOrderId() {
        return orderId;
    }
}
