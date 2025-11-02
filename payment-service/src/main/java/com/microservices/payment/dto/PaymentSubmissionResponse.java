package com.microservices.payment.dto;

public class PaymentSubmissionResponse {

    private String message;
    private PaymentDto payment;

    public PaymentSubmissionResponse() {
    }

    public PaymentSubmissionResponse(String message, PaymentDto payment) {
        this.message = message;
        this.payment = payment;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public PaymentDto getPayment() {
        return payment;
    }

    public void setPayment(PaymentDto payment) {
        this.payment = payment;
    }
}


