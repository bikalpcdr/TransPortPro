package com.payment.service;

import com.payment.dto.request.InitiatePaymentRequest;
import com.payment.dto.response.PaymentResponse;
import com.payment.event.PaymentEventPublisher;
import com.payment.mapper.PaymentMapper;
import com.transport.shared.entity.Booking;
import com.transport.shared.entity.Payment;
import com.transport.shared.entity.User;
import com.transport.shared.enums.PaymentStatus;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.repo.BookingRepository;
import com.transport.shared.repo.PaymentRepository;
import com.transport.shared.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentEventPublisher eventPublisher;

    private static final double TAX_RATE = 0.18; // 18% GST

    @Transactional
    public PaymentResponse initiatePayment(Long userId, InitiatePaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", request.getBookingId()));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        // Check if payment already exists
        paymentRepository.findByBookingId(request.getBookingId()).ifPresent(p -> {
            if (p.getStatus() == PaymentStatus.PAID) {
                throw new BusinessException("Payment already completed for this booking", "PAYMENT_EXISTS");
            }
        });

        double taxAmount = request.getAmount() * TAX_RATE;
        double finalAmount = request.getAmount() + taxAmount;
        String invoiceNumber = "INV-" + System.currentTimeMillis();

        Payment payment = Payment.builder()
                .booking(booking)
                .user(user)
                .amount(request.getAmount())
                .taxAmount(taxAmount)
                .discountAmount(0.0)
                .finalAmount(finalAmount)
                .currency("INR")
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.INITIATED)
                .paymentInitiatedAt(LocalDateTime.now())
                .customerEmail(request.getCustomerEmail())
                .customerPhone(request.getCustomerPhone())
                .billingAddress(request.getBillingAddress())
                .invoiceNumber(invoiceNumber)
                .build();

        payment = paymentRepository.save(payment);
        log.info("Payment initiated: {} for booking: {}", payment.getId(), request.getBookingId());
        return paymentMapper.toPaymentResponse(payment);
    }

    @Transactional
    public PaymentResponse confirmPayment(Long paymentId, String gatewayTransactionId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Payment already completed", "PAYMENT_ALREADY_PAID");
        }

        // Simulate gateway confirmation (in real impl, verify with gateway)
        String transactionId = gatewayTransactionId != null ? gatewayTransactionId
                : "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        payment.setTransactionId(transactionId);
        payment.setGatewayTransactionId(gatewayTransactionId);
        payment.markAsPaid();

        payment = paymentRepository.save(payment);

        eventPublisher.publishPaymentSuccess(
                payment.getBooking().getId(), payment.getId(),
                transactionId, payment.getFinalAmount());

        log.info("Payment confirmed: {} txn: {}", paymentId, transactionId);
        return paymentMapper.toPaymentResponse(payment);
    }

    @Transactional
    public PaymentResponse failPayment(Long paymentId, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        payment.markAsFailed();
        payment = paymentRepository.save(payment);

        eventPublisher.publishPaymentFailed(payment.getBooking().getId(), paymentId, reason);
        return paymentMapper.toPaymentResponse(payment);
    }

    @Transactional
    public PaymentResponse initiateRefund(Long paymentId, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", paymentId));

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new BusinessException("Only paid payments can be refunded", "INVALID_STATUS");
        }

        payment.initiateRefund(reason);
        payment = paymentRepository.save(payment);

        eventPublisher.publishRefundInitiated(payment.getBooking().getId(), paymentId, reason);
        return paymentMapper.toPaymentResponse(payment);
    }

    public PaymentResponse getByBookingId(Long bookingId) {
        return paymentMapper.toPaymentResponse(
                paymentRepository.findByBookingId(bookingId)
                        .orElseThrow(() -> new ResourceNotFoundException("Payment", "bookingId", bookingId.toString())));
    }

    public PaymentResponse getById(Long id) {
        return paymentMapper.toPaymentResponse(
                paymentRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Payment", id)));
    }

    public List<PaymentResponse> getUserPayments(Long userId) {
        return paymentRepository.findByUserId(userId)
                .stream().map(paymentMapper::toPaymentResponse).toList();
    }

    public Double getTotalCollectedToday() {
        return paymentRepository.sumCollectedAmountSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());
    }
}
