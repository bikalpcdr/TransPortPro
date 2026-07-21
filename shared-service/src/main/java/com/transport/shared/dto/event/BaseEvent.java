package com.transport.shared.dto.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEvent implements Serializable {
    private String eventId = UUID.randomUUID().toString();
    private String eventType;
    private Long timestamp = Instant.now().toEpochMilli();
    private String source;
    private String traceId;
    private String correlationId;
    private Integer version = 1;
}
