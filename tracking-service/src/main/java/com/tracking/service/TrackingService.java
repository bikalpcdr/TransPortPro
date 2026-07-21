package com.tracking.service;

import com.tracking.dto.request.TrackingUpdateRequest;
import com.tracking.repo.TrackingMongoRepository;
import com.tracking.entity.Tracking;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackingService {

    private final TrackingMongoRepository trackingRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final KafkaEventPublisher eventPublisher;

    public Tracking updateLocation(Long bookingId, Long driverId, TrackingUpdateRequest request) {
        Tracking tracking = Tracking.builder()
                .bookingId(bookingId)
                .driverId(driverId)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .speed(request.getSpeed())
                .heading(request.getHeading())
                .altitude(request.getAltitude())
                .accuracy(request.getAccuracy())
                .locationType(request.getLocationType())
                .status(request.getStatus())
                .batteryLevel(request.getBatteryLevel())
                .timestamp(LocalDateTime.now())
                .build();

        tracking = trackingRepository.save(tracking);

        messagingTemplate.convertAndSend("/topic/tracking/" + bookingId, tracking);

        eventPublisher.publish("transport.driver.location", driverId.toString(),
                "DRIVER_LOCATION_UPDATED", Map.of(
                        "bookingId", bookingId,
                        "driverId", driverId,
                        "latitude", request.getLatitude(),
                        "longitude", request.getLongitude(),
                        "speed", request.getSpeed() != null ? request.getSpeed() : 0.0
                ));

        log.debug("Location updated for booking: {}, driver: {}", bookingId, driverId);
        return tracking;
    }

    public Tracking getLatestLocation(Long bookingId) {
        return trackingRepository.findLatestByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "bookingId", bookingId.toString()));
    }

    public List<Tracking> getTrackingHistory(Long bookingId) {
        return trackingRepository.findByBookingIdOrderByTimestampDesc(bookingId);
    }

    public List<Tracking> getRecentTracking(Long bookingId, int minutes) {
        return trackingRepository.findRecentByBookingId(bookingId, LocalDateTime.now().minusMinutes(minutes));
    }

    public Tracking getDriverLatestLocation(Long driverId) {
        return trackingRepository.findLatestByDriverId(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "driverId", driverId.toString()));
    }
}
