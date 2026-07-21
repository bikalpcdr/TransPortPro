package com.transport.shared.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publish(String topic, String key, String eventType, Map<String, Object> payload) {
        Map<String, Object> event = new HashMap<>(payload);
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", eventType);
        event.put("timestamp", System.currentTimeMillis());
        try {
            kafkaTemplate.send(topic, key, event);
            log.debug("Published event [{}] to topic [{}]", eventType, topic);
        } catch (Exception e) {
            log.error("Failed to publish event [{}] to topic [{}]: {}", eventType, topic, e.getMessage());
        }
    }
}
