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
public class BookingConfirmedEvent extends BaseEvent{
    private Long bookingId;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String vehicleNumber;
    private String vehicleType;
    private Double pickupDistance;
    private Double estimatedArrivalTime; // in minutes
}
