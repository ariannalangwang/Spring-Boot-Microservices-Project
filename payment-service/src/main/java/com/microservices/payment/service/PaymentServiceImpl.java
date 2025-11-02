package com.microservices.payment.service;

import com.microservices.payment.dto.PagedPaymentResponse;
import com.microservices.payment.dto.PaymentDto;
import com.microservices.payment.entity.Payment;
import com.microservices.payment.exception.DatabaseOperationException;
import com.microservices.payment.exception.InvalidPaymentDataException;
import com.microservices.payment.exception.PaymentProcessingException;
import com.microservices.payment.mapper.PaymentMapper;
import com.microservices.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);
    
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    
    public PaymentServiceImpl(PaymentRepository paymentRepository, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
    }

    @Override
    public PagedPaymentResponse getPaymentsByUserId(Long userId, int page, int size) {
        logger.debug("Fetching payments by userId: {}, page: {}, size: {}", userId, page, size);
        
        // Validate input parameters
        validatePaginationParameters(userId, page, size);
        
        try {
            // Create pageable with sorting by createdAt descending (newest first)
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<Payment> paymentPage = paymentRepository.findByUserId(userId, pageable);
            
            // Convert entities to DTOs
            List<PaymentDto> paymentDtos = paymentPage.getContent().stream()
                    .map(paymentMapper::toDto)
                    .collect(Collectors.toList());
            
            return new PagedPaymentResponse(
                    paymentDtos,
                    paymentPage.hasNext(),
                    paymentPage.hasPrevious(),
                    paymentPage.getNumber(),
                    paymentPage.getTotalPages(),
                    paymentPage.getTotalElements(),
                    paymentPage.getSize()
            );
        } catch (DataAccessException ex) {
            logger.error("Database error while fetching payments for userId: {}", userId, ex);
            throw new DatabaseOperationException("findByUserId", "Payment", "Failed to fetch payments for user", ex);
        } catch (Exception ex) {
            logger.error("Unexpected error while fetching payments for userId: {}", userId, ex);
            throw new PaymentProcessingException("fetch", null, "Failed to fetch payments for user", ex);
        }
    }

    @Override
    public Optional<PaymentDto> getPaymentByUserIdAndOrderId(Long userId, String orderId) {
        logger.debug("Fetching payment by composite key userId={}, orderId={}", userId, orderId);
        
        // Validate input parameters
        validateUserIdAndOrderId(userId, orderId);
        
        try {
            return paymentRepository.findByUserIdAndOrderId(userId, orderId).map(paymentMapper::toDto);
        } catch (DataAccessException ex) {
            logger.error("Database error while fetching payment for userId={}, orderId={}", userId, orderId, ex);
            throw new DatabaseOperationException("findByUserIdAndOrderId", "Payment", "Failed to fetch payment", ex);
        } catch (Exception ex) {
            logger.error("Unexpected error while fetching payment for userId={}, orderId={}", userId, orderId, ex);
            throw new PaymentProcessingException("fetch", orderId, "Failed to fetch payment", ex);
        }
    }
    
    @Override
    public PaymentDto submitPayment(PaymentDto paymentDto) {
        // Validate payment data first (including null check)
        validatePaymentData(paymentDto);
        
        logger.info("Submitting payment for order: {}", paymentDto.getOrderId());
        
        try {
            // Idempotency: return existing payment if already processed for this order
            var existing = paymentRepository.findByUserIdAndOrderId(paymentDto.getUserId(), paymentDto.getOrderId());
            if (existing.isPresent()) {
                logger.info("Payment already exists for userId={}, orderId={} -> paymentId={} (idempotent)", 
                    paymentDto.getUserId(), paymentDto.getOrderId(), existing.get().getId());
                return paymentMapper.toDto(existing.get());
            }

            Payment payment = new Payment(
                paymentDto.getOrderId(),
                paymentDto.getUserId(),
                paymentDto.getAmount()
            );
            payment.setCreatedAt(LocalDateTime.now());
            
            Payment savedPayment;
            try {
                savedPayment = paymentRepository.save(payment);
            } catch (DataIntegrityViolationException ex) {
                // Handle race condition when duplicate order_id hits the unique constraint
                logger.warn("Unique constraint hit for userId={}, orderId={}. Returning existing payment.", 
                    paymentDto.getUserId(), paymentDto.getOrderId());
                var existingAfterConstraint = paymentRepository.findByUserIdAndOrderId(paymentDto.getUserId(), paymentDto.getOrderId());
                if (existingAfterConstraint.isPresent()) {
                    return paymentMapper.toDto(existingAfterConstraint.get());
                } else {
                    throw new PaymentProcessingException("submit", paymentDto.getOrderId(), 
                        "Payment constraint violation but payment not found", ex);
                }
            } catch (DataAccessException ex) {
                logger.error("Database error while saving payment for orderId: {}", paymentDto.getOrderId(), ex);
                throw new DatabaseOperationException("save", "Payment", "Failed to save payment", ex);
            }
            
            logger.info("Payment submitted successfully with ID: {}", savedPayment.getId());
            return paymentMapper.toDto(savedPayment);
            
        } catch (InvalidPaymentDataException | PaymentProcessingException | DatabaseOperationException ex) {
            // Re-throw our custom exceptions
            throw ex;
        } catch (Exception ex) {
            logger.error("Unexpected error while submitting payment for orderId: {}", paymentDto.getOrderId(), ex);
            throw new PaymentProcessingException("submit", paymentDto.getOrderId(), "Failed to submit payment", ex);
        }
    }

    @Override
    @Transactional
    public void reversePayment(Long userId, String orderId) {
        logger.info("Reversing payment with userId={}, orderId={}", userId, orderId);

        // Validate input parameters
        validateUserIdAndOrderId(userId, orderId);

        try {
            var existing = paymentRepository.findByUserIdAndOrderId(userId, orderId);
            if (existing.isEmpty()) {
                logger.info("No payment found for userId={}, orderId={} (idempotent reverse)", userId, orderId);
                return;
            }

            paymentRepository.deleteByUserIdAndOrderId(userId, orderId);
            logger.info("Payment reversed successfully for userId={}, orderId={}", userId, orderId);
            
        } catch (DataAccessException ex) {
            logger.error("Database error while reversing payment for userId={}, orderId={}", userId, orderId, ex);
            throw new DatabaseOperationException("deleteByUserIdAndOrderId", "Payment", "Failed to reverse payment", ex);
        } catch (Exception ex) {
            logger.error("Unexpected error while reversing payment for userId={}, orderId={}", userId, orderId, ex);
            throw new PaymentProcessingException("reverse", orderId, "Failed to reverse payment", ex);
        }
    }

    // Validation helper methods
    private void validatePaginationParameters(Long userId, int page, int size) {
        if (userId == null || userId <= 0) {
            throw new InvalidPaymentDataException("userId", userId, "User ID must be a positive number");
        }
        if (page < 0) {
            throw new InvalidPaymentDataException("page", page, "Page number must be non-negative");
        }
        if (size <= 0 || size > 100) {
            throw new InvalidPaymentDataException("size", size, "Page size must be between 1 and 100");
        }
    }

    private void validateUserIdAndOrderId(Long userId, String orderId) {
        if (userId == null || userId <= 0) {
            throw new InvalidPaymentDataException("userId", userId, "User ID must be a positive number");
        }
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new InvalidPaymentDataException("orderId", orderId, "Order ID cannot be null or empty");
        }
    }

    private void validatePaymentData(PaymentDto paymentDto) {
        if (paymentDto == null) {
            throw new InvalidPaymentDataException("Payment data cannot be null");
        }
        
        validateUserIdAndOrderId(paymentDto.getUserId(), paymentDto.getOrderId());
        
        if (paymentDto.getAmount() == null) {
            throw new InvalidPaymentDataException("amount", null, "Payment amount cannot be null");
        }
        if (paymentDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentDataException("amount", paymentDto.getAmount(), "Payment amount must be positive");
        }
        if (paymentDto.getAmount().scale() > 2) {
            throw new InvalidPaymentDataException("amount", paymentDto.getAmount(), "Payment amount cannot have more than 2 decimal places");
        }
    }
}
