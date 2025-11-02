package com.microservices.payment.service;

import com.microservices.payment.dto.PagedPaymentResponse;
import com.microservices.payment.dto.PaymentDto;
import com.microservices.payment.entity.Payment;
import com.microservices.payment.exception.DatabaseOperationException;
import com.microservices.payment.exception.InvalidPaymentDataException;
import com.microservices.payment.mapper.PaymentMapper;
import com.microservices.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentServiceImpl Tests")
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;
    
    @Mock
    private PaymentMapper paymentMapper;
    
    @InjectMocks
    private PaymentServiceImpl paymentService;
    
    private Payment testPayment;
    private PaymentDto testPaymentDto;
    private final Long TEST_USER_ID = 1L;
    private final String TEST_ORDER_ID = "order-123";
    private final BigDecimal TEST_AMOUNT = new BigDecimal("99.99");
    
    @BeforeEach
    void setUp() {
        testPayment = new Payment(TEST_ORDER_ID, TEST_USER_ID, TEST_AMOUNT);
        testPayment.setId(1L);
        testPayment.setCreatedAt(LocalDateTime.now());
        
        testPaymentDto = new PaymentDto(TEST_ORDER_ID, TEST_USER_ID, TEST_AMOUNT);
        testPaymentDto.setId(1L);
        testPaymentDto.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should return paged payments successfully with valid parameters")
    void getPaymentsByUserId_WithValidParameters_ShouldReturnPagedPaymentsSuccessfully() {
        // Given
        int page = 0;
        int size = 10;
        Pageable expectedPageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Payment> mockPage = new PageImpl<>(List.of(testPayment), expectedPageable, 1);
        
        when(paymentRepository.findByUserId(TEST_USER_ID, expectedPageable)).thenReturn(mockPage);
        when(paymentMapper.toDto(testPayment)).thenReturn(testPaymentDto);
        
        // When
        PagedPaymentResponse result = paymentService.getPaymentsByUserId(TEST_USER_ID, page, size);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0)).isEqualTo(testPaymentDto);
        assertThat(result.getCurrentPage()).isEqualTo(page);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(size);
        assertThat(result.isHasNext()).isFalse();
        assertThat(result.isHasPrevious()).isFalse();
        
        verify(paymentRepository).findByUserId(TEST_USER_ID, expectedPageable);
        verify(paymentMapper).toDto(testPayment);
    }
    
    @Test
    @DisplayName("Should return empty page when no payments found")
    void getPaymentsByUserId_WithNoPaymentsFound_ShouldReturnEmptyPage() {
        // Given
        int page = 0;
        int size = 10;
        Pageable expectedPageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Payment> emptyPage = new PageImpl<>(Collections.emptyList(), expectedPageable, 0);
        
        when(paymentRepository.findByUserId(TEST_USER_ID, expectedPageable)).thenReturn(emptyPage);
        
        // When
        PagedPaymentResponse result = paymentService.getPaymentsByUserId(TEST_USER_ID, page, size);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getItems()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);

        verify(paymentRepository).findByUserId(TEST_USER_ID, expectedPageable);
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for null userId")
    void getPaymentsByUserId_WithNullUserId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(null, 0, 10))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");

        verify(paymentRepository, never()).findByUserId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid userId")
    void getPaymentsByUserId_WithInvalidUserId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(0L, 0, 10))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");

        verify(paymentRepository, never()).findByUserId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for negative page number")
    void getPaymentsByUserId_WithNegativePageNumber_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(TEST_USER_ID, -1, 10))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Page number must be non-negative");

        verify(paymentRepository, never()).findByUserId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid page size")
    void getPaymentsByUserId_WithInvalidPageSize_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(TEST_USER_ID, 0, 0))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Page size must be between 1 and 100");
                
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(TEST_USER_ID, 0, 101))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Page size must be between 1 and 100");

        verify(paymentRepository, never()).findByUserId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw DatabaseOperationException on data access exception")
    void getPaymentsByUserId_WithDataAccessException_ShouldThrowDatabaseOperationException() {
        // Given
        when(paymentRepository.findByUserId(any(), any())).thenThrow(new DataAccessException("DB Error") {});
        
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentsByUserId(TEST_USER_ID, 0, 10))
                .isInstanceOf(DatabaseOperationException.class)
                .hasMessageContaining("Failed to fetch payments for user");

        verify(paymentRepository).findByUserId(any(), any());
    }

    @Test
    @DisplayName("Should return payment when found by user ID and order ID")
    void getPaymentByUserIdAndOrderId_WithValidParameters_ShouldReturnPayment() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.of(testPayment));
        when(paymentMapper.toDto(testPayment)).thenReturn(testPaymentDto);
        
        // When
        Optional<PaymentDto> result = paymentService.getPaymentByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testPaymentDto);
        
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentMapper).toDto(testPayment);
    }
    
    @Test
    @DisplayName("Should return empty optional when payment not found")
    void getPaymentByUserIdAndOrderId_WithPaymentNotFound_ShouldReturnEmptyOptional() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.empty());
        
        // When
        Optional<PaymentDto> result = paymentService.getPaymentByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        
        // Then
        assertThat(result).isEmpty();
        
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verifyNoInteractions(paymentMapper);
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid user ID parameters")
    void getPaymentByUserIdAndOrderId_WithInvalidUserId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentByUserIdAndOrderId(null, TEST_ORDER_ID))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");
                
        assertThatThrownBy(() -> paymentService.getPaymentByUserIdAndOrderId(0L, TEST_ORDER_ID))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
    }

    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid order ID parameters")
    void getPaymentByUserIdAndOrderId_WithInvalidOrderId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentByUserIdAndOrderId(TEST_USER_ID, null))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Order ID cannot be null or empty");
                
        assertThatThrownBy(() -> paymentService.getPaymentByUserIdAndOrderId(TEST_USER_ID, ""))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Order ID cannot be null or empty");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw DatabaseOperationException on data access exception when getting payment by IDs")
    void getPaymentByUserIdAndOrderId_WithDataAccessException_ShouldThrowDatabaseOperationException() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(any(), any()))
                .thenThrow(new DataAccessException("DB Error") {});
        
        // When & Then
        assertThatThrownBy(() -> paymentService.getPaymentByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .isInstanceOf(DatabaseOperationException.class)
                .hasMessageContaining("Failed to fetch payment");

        verify(paymentRepository).findByUserIdAndOrderId(any(), any());
    }

    @Test
    @DisplayName("Should submit payment successfully")
    void submitPayment_WithValidPayment_ShouldSubmitPaymentSuccessfully() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
        when(paymentMapper.toDto(testPayment)).thenReturn(testPaymentDto);
        
        // When
        PaymentDto result = paymentService.submitPayment(testPaymentDto);
        
        // Then
        assertThat(result).isEqualTo(testPaymentDto);
        
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentMapper).toDto(testPayment);
    }
    
    @Test
    @DisplayName("Should return existing payment for idempotent request")
    void submitPayment_WithExistingPayment_ShouldReturnExistingPayment() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.of(testPayment));
        when(paymentMapper.toDto(testPayment)).thenReturn(testPaymentDto);
        
        // When
        PaymentDto result = paymentService.submitPayment(testPaymentDto);
        
        // Then
        assertThat(result).isEqualTo(testPaymentDto);
        
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository, never()).save(any());
        verify(paymentMapper).toDto(testPayment);
    }
    
    @Test
    @DisplayName("Should handle data integrity violation gracefully")
    void submitPayment_WithDataIntegrityViolation_ShouldHandleGracefully() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class)))
                .thenThrow(new DataIntegrityViolationException("Unique constraint violation"));
        when(paymentMapper.toDto(testPayment)).thenReturn(testPaymentDto);
        
        // When
        PaymentDto result = paymentService.submitPayment(testPaymentDto);
        
        // Then
        assertThat(result).isEqualTo(testPaymentDto);
        
        verify(paymentRepository, times(2)).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentMapper).toDto(testPayment);
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for null payment data")
    void submitPayment_WithNullPaymentData_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.submitPayment(null))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Payment data cannot be null");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for null payment amount")
    void submitPayment_WithNullAmount_ShouldThrowInvalidPaymentDataException() {
        // Given
        PaymentDto invalidPayment = new PaymentDto(TEST_ORDER_ID, TEST_USER_ID, null);
        
        // When & Then
        assertThatThrownBy(() -> paymentService.submitPayment(invalidPayment))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Payment amount cannot be null");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidPaymentDataException for negative payment amount")
    void submitPayment_WithNegativeAmount_ShouldThrowInvalidPaymentDataException() {
        // Given
        PaymentDto negativeAmountPayment = new PaymentDto(TEST_ORDER_ID, TEST_USER_ID, BigDecimal.valueOf(-10));
        
        // When & Then
        assertThatThrownBy(() -> paymentService.submitPayment(negativeAmountPayment))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Payment amount must be positive");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw InvalidPaymentDataException for high precision payment amount")
    void submitPayment_WithHighPrecisionAmount_ShouldThrowInvalidPaymentDataException() {
        // Given
        PaymentDto highPrecisionPayment = new PaymentDto(TEST_ORDER_ID, TEST_USER_ID, new BigDecimal("10.123"));
        
        // When & Then
        assertThatThrownBy(() -> paymentService.submitPayment(highPrecisionPayment))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Payment amount cannot have more than 2 decimal places");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should throw DatabaseOperationException on data access exception when submitting payment")
    void submitPayment_WithDataAccessException_ShouldThrowDatabaseOperationException() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class)))
                .thenThrow(new DataAccessException("DB Error") {});
        
        // When & Then
        assertThatThrownBy(() -> paymentService.submitPayment(testPaymentDto))
                .isInstanceOf(DatabaseOperationException.class)
                .hasMessageContaining("Failed to save payment");

        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Should reverse payment successfully")
    void reversePayment_WithExistingPayment_ShouldReversePaymentSuccessfully() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.of(testPayment));
        
        // When
        paymentService.reversePayment(TEST_USER_ID, TEST_ORDER_ID);
        
        // Then
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository).deleteByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
    }
    
    @Test
    @DisplayName("Should handle idempotent reverse when payment not found")
    void reversePayment_WithPaymentNotFound_ShouldHandleIdempotentReverse() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.empty());
        
        // When
        paymentService.reversePayment(TEST_USER_ID, TEST_ORDER_ID);
        
        // Then
        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository, never()).deleteByUserIdAndOrderId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid user ID when reversing payment")
    void reversePayment_WithInvalidUserId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.reversePayment(null, TEST_ORDER_ID))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");
                
        assertThatThrownBy(() -> paymentService.reversePayment(0L, TEST_ORDER_ID))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("User ID must be a positive number");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).deleteByUserIdAndOrderId(any(), any());
    }

    @Test
    @DisplayName("Should throw InvalidPaymentDataException for invalid order ID when reversing payment")
    void reversePayment_WithInvalidOrderId_ShouldThrowInvalidPaymentDataException() {
        // When & Then
        assertThatThrownBy(() -> paymentService.reversePayment(TEST_USER_ID, null))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Order ID cannot be null or empty");
                
        assertThatThrownBy(() -> paymentService.reversePayment(TEST_USER_ID, ""))
                .isInstanceOf(InvalidPaymentDataException.class)
                .hasMessageContaining("Order ID cannot be null or empty");

        verify(paymentRepository, never()).findByUserIdAndOrderId(any(), any());
        verify(paymentRepository, never()).deleteByUserIdAndOrderId(any(), any());
    }
    
    @Test
    @DisplayName("Should throw DatabaseOperationException on data access exception when reversing payment")
    void reversePayment_WithDataAccessException_ShouldThrowDatabaseOperationException() {
        // Given
        when(paymentRepository.findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID))
                .thenReturn(Optional.of(testPayment));
        doThrow(new DataAccessException("DB Error") {})
                .when(paymentRepository).deleteByUserIdAndOrderId(any(), any());
        
        // When & Then
        assertThatThrownBy(() -> paymentService.reversePayment(TEST_USER_ID, TEST_ORDER_ID))
                .isInstanceOf(DatabaseOperationException.class)
                .hasMessageContaining("Failed to reverse payment");

        verify(paymentRepository).findByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
        verify(paymentRepository).deleteByUserIdAndOrderId(TEST_USER_ID, TEST_ORDER_ID);
    }
}