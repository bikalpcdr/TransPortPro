package com.tracking.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TrackingUpdateRequest {
    @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
    private Double latitude;

    @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
    private Double longitude;

    private Double speed;
    private Double heading;
    private Double altitude;
    private Double accuracy;
    private String locationType;
    private String status;
    private Integer batteryLevel;
}
