package com.matching.event;

import com.matching.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingEventConsumer {

    private final MatchingService matchingService;

    @KafkaListener(topics = "transport.booking.event", groupId = "matching-service-group")
    public void onBookingEvent(Map<String, Object> event) {
        String eventType = (String) event.get("eventType");
        if ("BOOKING_CREATED".equals(eventType)) {
            Long bookingId = ((Number) event.get("bookingId")).longValue();
            log.info("Received BOOKING_CREATED event for bookingId: {}", bookingId);
            try {
                matchingService.autoAssignBestDriver(bookingId);
            } catch (Exception e) {
                log.error("Auto-assign failed for booking {}: {}", bookingId, e.getMessage());
            }
        }
    }
}
