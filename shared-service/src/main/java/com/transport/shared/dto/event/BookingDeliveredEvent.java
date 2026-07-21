package com.transport.shared.dto.event;

import com.transport.shared.enums.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BookingDeliveredEvent extends BaseEvent{
    private Long bookingId;
    private Long driverId;
    private DeliveryStatus deliveryStatus; // DELIVERED, PARTIALLY_DELIVERED, DAMAGED
    private String deliveryNotes;
    private Double actualDistance;
    private Double actualPrice;
    private Long deliveryTime; // timestamp
    private String signatureUrl; // digital signature
}
