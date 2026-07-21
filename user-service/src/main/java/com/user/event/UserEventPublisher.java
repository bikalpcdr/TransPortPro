package com.user.event;

import com.transport.shared.entity.User;
import com.transport.shared.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private final KafkaEventPublisher publisher;

    private static final String TOPIC = "transport.user.event";

    public void publishUserRegisteredEvent(User user) {
        publisher.publish(TOPIC, user.getId().toString(), "USER_REGISTERED", Map.of(
                "userId", user.getId(),
                "email", user.getEmail(),
                "phone", user.getPhone(),
                "role", user.getRole().name()
        ));
    }

    public void publishUserLoggedInEvent(User user) {
        publisher.publish(TOPIC, user.getId().toString(), "USER_LOGGED_IN", Map.of(
                "userId", user.getId(),
                "email", user.getEmail()
        ));
    }

    public void publishUserLoggedOutEvent(Long userId) {
        publisher.publish(TOPIC, userId.toString(), "USER_LOGGED_OUT",
                Map.of("userId", userId));
    }

    public void publishUserProfileUpdatedEvent(User user) {
        publisher.publish(TOPIC, user.getId().toString(), "USER_PROFILE_UPDATED", Map.of(
                "userId", user.getId(),
                "email", user.getEmail()
        ));
    }
}
