package com.matching.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MatchResult {
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private Double rating;
    private Double distanceKm;
    private Double estimatedArrivalMinutes;
    private String vehicleType;
    private String vehicleRegistration;
    private Double vehicleCapacityKg;
    private Double score;
}
