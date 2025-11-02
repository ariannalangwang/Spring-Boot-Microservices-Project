package com.microservices.payment.service;

import com.microservices.payment.dto.PagedPaymentResponse;
import com.microservices.payment.dto.PaymentDto;

import java.util.Optional;

public interface PaymentService {
    
    PaymentDto submitPayment(PaymentDto paymentDto);
    
    PagedPaymentResponse getPaymentsByUserId(Long userId, int page, int size);
    
    Optional<PaymentDto> getPaymentByUserIdAndOrderId(Long userId, String orderId);
    
    void reversePayment(Long userId, String orderId);
}
