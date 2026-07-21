package com.booking.event;

import com.transport.shared.entity.Booking;
import com.transport.shared.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class BookingEventPublisher {

    private final KafkaEventPublisher publisher;

    private static final String TOPIC = "transport.booking.event";

    public void publishBookingCreated(Booking booking) {
        publisher.publish(TOPIC, booking.getId().toString(), "BOOKING_CREATED", Map.of(
                "bookingId", booking.getId(),
                "userId", booking.getUser().getId(),
                "pickupLatitude", booking.getPickupLatitude(),
                "pickupLongitude", booking.getPickupLongitude(),
                "dropLatitude", booking.getDropLatitude(),
                "dropLongitude", booking.getDropLongitude(),
                "estimatedPrice", booking.getEstimatedPrice(),
                "priority", booking.getPriority().name()
        ));
    }

    public void publishBookingCancelled(Long bookingId, String reason) {
        publisher.publish(TOPIC, bookingId.toString(), "BOOKING_CANCELLED",
                Map.of("bookingId", bookingId, "reason", reason));
    }

    public void publishBookingCompleted(Booking booking) {
        publisher.publish(TOPIC, booking.getId().toString(), "BOOKING_COMPLETED", Map.of(
                "bookingId", booking.getId(),
                "driverId", booking.getDriver() != null ? booking.getDriver().getId() : 0L,
                "finalPrice", booking.getFinalPrice() != null ? booking.getFinalPrice() : 0.0
        ));
    }
}
