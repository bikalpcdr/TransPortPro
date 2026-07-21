package com.notification.event;

import com.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "transport.user.event", groupId = "notification-service-group")
    public void onUserEvent(Map<String, Object> event) {
        notificationService.processEvent(event);
    }

    @KafkaListener(topics = "transport.booking.event", groupId = "notification-service-group")
    public void onBookingEvent(Map<String, Object> event) {
        notificationService.processEvent(event);
    }

    @KafkaListener(topics = "transport.payment.event", groupId = "notification-service-group")
    public void onPaymentEvent(Map<String, Object> event) {
        notificationService.processEvent(event);
    }

    @KafkaListener(topics = "transport.driver.event", groupId = "notification-service-group")
    public void onDriverEvent(Map<String, Object> event) {
        notificationService.processEvent(event);
    }
}
