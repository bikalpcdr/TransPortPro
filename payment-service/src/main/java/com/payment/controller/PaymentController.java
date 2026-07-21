package com.payment.controller;

import com.payment.dto.request.InitiatePaymentRequest;
import com.payment.dto.response.PaymentResponse;
import com.payment.service.PaymentService;
import com.transport.shared.annotation.SuccessMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/user/{userId}/initiate")
    @SuccessMessage(entity = "Payment", action = "initiated")
    public PaymentResponse initiate(@PathVariable Long userId,
                                    @Valid @RequestBody InitiatePaymentRequest request) {
        return paymentService.initiatePayment(userId, request);
    }

    @PutMapping("/{id}/confirm")
    @SuccessMessage(entity = "Payment", action = "confirmed")
    public PaymentResponse confirm(@PathVariable Long id,
                                   @RequestParam(required = false) String gatewayTransactionId) {
        return paymentService.confirmPayment(id, gatewayTransactionId);
    }

    @PutMapping("/{id}/fail")
    @SuccessMessage(entity = "Payment", action = "failed")
    public PaymentResponse fail(@PathVariable Long id, @RequestParam String reason) {
        return paymentService.failPayment(id, reason);
    }

    @PutMapping("/{id}/refund")
    @SuccessMessage(entity = "Refund", action = "initiated")
    public PaymentResponse refund(@PathVariable Long id, @RequestParam String reason) {
        return paymentService.initiateRefund(id, reason);
    }

    @GetMapping("/{id}")
    @SuccessMessage(entity = "Payment", action = "fetched")
    public PaymentResponse getById(@PathVariable Long id) {
        return paymentService.getById(id);
    }

    @GetMapping("/booking/{bookingId}")
    @SuccessMessage(entity = "Payment", action = "fetched")
    public PaymentResponse getByBooking(@PathVariable Long bookingId) {
        return paymentService.getByBookingId(bookingId);
    }

    @GetMapping("/user/{userId}")
    @SuccessMessage(entity = "Payments", action = "fetched")
    public List<PaymentResponse> getUserPayments(@PathVariable Long userId) {
        return paymentService.getUserPayments(userId);
    }

    @GetMapping("/stats/collected-today")
    @SuccessMessage(entity = "Payment stats", action = "fetched")
    public Double collectedToday() {
        return paymentService.getTotalCollectedToday();
    }
}
