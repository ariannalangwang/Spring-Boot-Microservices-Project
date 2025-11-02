package com.microservices.payment.exception;

public class PaymentProcessingException extends RuntimeException {

    private final String operation;
    private final String orderId;

    public PaymentProcessingException(String message) {
        super(message);
        this.operation = null;
        this.orderId = null;
    }

    public PaymentProcessingException(String operation, String orderId, String message) {
        super(String.format("Payment processing failed for operation '%s' on orderId='%s': %s", operation, orderId, message));
        this.operation = operation;
        this.orderId = orderId;
    }

    public PaymentProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.operation = null;
        this.orderId = null;
    }

    public PaymentProcessingException(String operation, String orderId, String message, Throwable cause) {
        super(String.format("Payment processing failed for operation '%s' on orderId='%s': %s", operation, orderId, message), cause);
        this.operation = operation;
        this.orderId = orderId;
    }

    public String getOperation() {
        return operation;
    }

    public String getOrderId() {
        return orderId;
    }
}
