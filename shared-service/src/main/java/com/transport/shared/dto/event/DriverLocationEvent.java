package com.transport.shared.dto.event;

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
public class DriverLocationEvent extends BaseEvent {
    private Long driverId;
    private Double latitude;
    private Double longitude;
    private Double speed; // km/h
    private Double heading; // direction in degrees
    private Status status; // AVAILABLE, BUSY, OFFLINE
    private Long bookingId; // If busy, which booking

    public enum Status {
        AVAILABLE, BUSY, OFFLINE
    }
}
