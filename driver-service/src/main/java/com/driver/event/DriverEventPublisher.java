package com.driver.event;

import com.transport.shared.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class DriverEventPublisher {

    private final KafkaEventPublisher publisher;

    private static final String TOPIC = "transport.driver.event";
    private static final String LOCATION_TOPIC = "transport.driver.location";

    public void publishDriverRegistered(Long driverId, String email) {
        publisher.publish(TOPIC, driverId.toString(), "DRIVER_REGISTERED",
                Map.of("driverId", driverId, "email", email));
    }

    public void publishDriverVerified(Long driverId) {
        publisher.publish(TOPIC, driverId.toString(), "DRIVER_VERIFIED",
                Map.of("driverId", driverId));
    }

    public void publishDriverLocation(Long driverId, Double lat, Double lng, String status) {
        publisher.publish(LOCATION_TOPIC, driverId.toString(), "DRIVER_LOCATION_UPDATED",
                Map.of("driverId", driverId, "latitude", lat, "longitude", lng, "status", status));
    }
}
