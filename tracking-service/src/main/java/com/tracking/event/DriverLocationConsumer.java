package com.tracking.event;

import com.tracking.dto.request.TrackingUpdateRequest;
import com.tracking.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DriverLocationConsumer {

    private final TrackingService trackingService;

    @KafkaListener(topics = "transport.driver.location", groupId = "tracking-service-group")
    public void onDriverLocation(Map<String, Object> event) {
        try {
            Long bookingId = event.get("bookingId") != null ? ((Number) event.get("bookingId")).longValue() : null;
            Long driverId = ((Number) event.get("driverId")).longValue();
            if (bookingId == null) return;

            TrackingUpdateRequest request = new TrackingUpdateRequest();
            request.setLatitude(((Number) event.get("latitude")).doubleValue());
            request.setLongitude(((Number) event.get("longitude")).doubleValue());
            if (event.get("speed") != null) request.setSpeed(((Number) event.get("speed")).doubleValue());

            trackingService.updateLocation(bookingId, driverId, request);
        } catch (Exception e) {
            log.error("Error processing driver location event: {}", e.getMessage());
        }
    }
}
