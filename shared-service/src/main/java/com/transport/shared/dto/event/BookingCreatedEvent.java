package com.transport.shared.dto.event;

import com.transport.shared.model.Location;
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
public class BookingCreatedEvent extends BaseEvent {
    private Long bookingId;
    private Long userId;
    private String userEmail;
    private String goodsDescription;
    private Double weight;
    private Integer quantity;
    private Location pickup;
    private Location drop;
    private Double estimatedPrice;
    private Priority priority; // NORMAL, URGENT, EXPRESS

    public enum Priority {
        NORMAL, URGENT, EXPRESS
    }
}
