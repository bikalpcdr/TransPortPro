package com.transport.shared.dto.event;

import lombok.*;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PaymentSuccessEvent extends BaseEvent{
    private Long bookingId;
    private String transactionId;
    private Double amount;
    private String paymentMethod;
    private String paymentGateway;
    private Long paidAt;
    private String receiptUrl;
}
