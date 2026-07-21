package com.payment.dto.response;

import com.transport.shared.enums.PaymentMethod;
import com.transport.shared.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
    private Long id;
    private Long bookingId;
    private Long userId;
    private Double amount;
    private Double taxAmount;
    private Double discountAmount;
    private Double finalAmount;
    private String currency;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private PaymentStatus status;
    private LocalDateTime paymentInitiatedAt;
    private LocalDateTime paymentCompletedAt;
    private String receiptUrl;
    private String invoiceNumber;
}
