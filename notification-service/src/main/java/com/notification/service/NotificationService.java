package com.notification.service;

import com.notification.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final EmailService emailService;

    public void notifyUserRegistered(String email) {
        emailService.sendEmail(NotificationMessage.builder()
                .to(email)
                .subject("Welcome to TransPortPro!")
                .body("Your account has been created successfully. Start booking transport now!")
                .type("EMAIL").build());
    }

    public void notifyBookingCreated(String email, Long bookingId, Double estimatedPrice) {
        emailService.sendEmail(NotificationMessage.builder()
                .to(email)
                .subject("Booking Confirmed - #" + bookingId)
                .body(String.format("Your booking #%d has been created. Estimated price: ₹%.2f. Finding a driver...",
                        bookingId, estimatedPrice))
                .type("EMAIL").build());
    }

    public void notifyDriverAssigned(String email, Long bookingId, String driverName, String driverPhone) {
        emailService.sendEmail(NotificationMessage.builder()
                .to(email)
                .subject("Driver Assigned - Booking #" + bookingId)
                .body(String.format("Driver %s (Phone: %s) assigned to booking #%d.",
                        driverName, driverPhone, bookingId))
                .type("EMAIL").build());
    }

    public void notifyPaymentSuccess(String email, Long bookingId, String transactionId, Double amount) {
        emailService.sendEmail(NotificationMessage.builder()
                .to(email)
                .subject("Payment Successful - Booking #" + bookingId)
                .body(String.format("Payment of ₹%.2f received for booking #%d. Transaction ID: %s",
                        amount, bookingId, transactionId))
                .type("EMAIL").build());
    }

    public void notifyBookingCompleted(String email, Long bookingId) {
        emailService.sendEmail(NotificationMessage.builder()
                .to(email)
                .subject("Delivery Completed - Booking #" + bookingId)
                .body(String.format("Your goods have been delivered for booking #%d. Please rate your experience!", bookingId))
                .type("EMAIL").build());
    }

    public void processEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        log.info("Processing notification for event: {}", eventType);
        try {
            switch (eventType) {
                case "USER_REGISTERED" -> notifyUserRegistered(
                        (String) event.get("email"));
                case "BOOKING_CREATED" -> notifyBookingCreated(
                        (String) event.get("email"),
                        ((Number) event.get("bookingId")).longValue(),
                        event.get("estimatedPrice") != null ? ((Number) event.get("estimatedPrice")).doubleValue() : 0.0);
                case "DRIVER_ASSIGNED" -> notifyDriverAssigned(
                        (String) event.get("email"),
                        ((Number) event.get("bookingId")).longValue(),
                        (String) event.getOrDefault("driverName", ""),
                        (String) event.getOrDefault("driverPhone", ""));
                case "PAYMENT_SUCCESS" -> notifyPaymentSuccess(
                        (String) event.get("email"),
                        ((Number) event.get("bookingId")).longValue(),
                        (String) event.get("transactionId"),
                        ((Number) event.get("amount")).doubleValue());
                case "BOOKING_COMPLETED" -> notifyBookingCompleted(
                        (String) event.get("email"),
                        ((Number) event.get("bookingId")).longValue());
                default -> log.debug("No notification handler for event: {}", eventType);
            }
        } catch (Exception e) {
            log.error("Error processing notification event {}: {}", eventType, e.getMessage());
        }
    }
}
