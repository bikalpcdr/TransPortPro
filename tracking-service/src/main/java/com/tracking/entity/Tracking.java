package com.tracking.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "tracking")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tracking {

    @Id
    private String id;

    @Indexed
    private Long bookingId;

    @Indexed
    private Long driverId;

    private Double latitude;
    private Double longitude;
    private Double speed;
    private Double heading;
    private Double altitude;
    private Double accuracy;
    private String locationType;
    private String status;
    private String address;
    private LocalDateTime timestamp;
    private String geohash;
    private Integer batteryLevel;
    private Boolean isSimulated = false;
    private String metadata;

    public static Tracking of(Long bookingId, Long driverId, Double lat, Double lng) {
        return Tracking.builder()
                .bookingId(bookingId)
                .driverId(driverId)
                .latitude(lat)
                .longitude(lng)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
