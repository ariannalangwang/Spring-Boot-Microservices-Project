package com.microservices.payment.exception;

public class InvalidPaymentDataException extends RuntimeException {

    private final String field;
    private final Object value;

    public InvalidPaymentDataException(String message) {
        super(message);
        this.field = null;
        this.value = null;
    }

    public InvalidPaymentDataException(String field, Object value, String message) {
        super(String.format("Invalid payment data for field '%s' with value '%s': %s", field, value, message));
        this.field = field;
        this.value = value;
    }

    public InvalidPaymentDataException(String message, Throwable cause) {
        super(message, cause);
        this.field = null;
        this.value = null;
    }

    public String getField() {
        return field;
    }

    public Object getValue() {
        return value;
    }
}
