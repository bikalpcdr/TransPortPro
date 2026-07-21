package com.payment.event;

import com.transport.shared.kafka.KafkaEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentEventPublisher {

    private final KafkaEventPublisher publisher;

    private static final String TOPIC = "transport.payment.event";

    public void publishPaymentSuccess(Long bookingId, Long paymentId, String transactionId, Double amount) {
        publisher.publish(TOPIC, bookingId.toString(), "PAYMENT_SUCCESS", Map.of(
                "bookingId", bookingId,
                "paymentId", paymentId,
                "transactionId", transactionId,
                "amount", amount
        ));
    }

    public void publishPaymentFailed(Long bookingId, Long paymentId, String reason) {
        publisher.publish(TOPIC, bookingId.toString(), "PAYMENT_FAILED", Map.of(
                "bookingId", bookingId,
                "paymentId", paymentId,
                "reason", reason
        ));
    }

    public void publishRefundInitiated(Long bookingId, Long paymentId, String reason) {
        publisher.publish(TOPIC, bookingId.toString(), "REFUND_INITIATED", Map.of(
                "bookingId", bookingId,
                "paymentId", paymentId,
                "reason", reason
        ));
    }
}
