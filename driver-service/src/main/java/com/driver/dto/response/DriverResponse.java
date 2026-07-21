package com.driver.dto.response;

import com.transport.shared.enums.DriverStatus;
import com.transport.shared.enums.DriverVerificationStatus;
import com.transport.shared.enums.FuelType;
import com.transport.shared.enums.VehicleType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DriverResponse {
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String driverLicenseNumber;
    private LocalDateTime licenseExpiryDate;
    private Boolean licenseVerified;
    private DriverVerificationStatus verificationStatus;
    private DriverStatus status;
    private Double currentLatitude;
    private Double currentLongitude;
    private LocalDateTime lastLocationUpdate;
    private Integer totalDeliveries;
    private Double totalEarnings;
    private Double rating;
    private Integer totalRatings;
    private Double acceptanceRate;
    private Double completionRate;
    private VehicleType vehicleType;
    private String vehicleRegistration;
    private Double vehicleCapacityKg;
    private FuelType fuelType;
    private String vehicleModel;
    private String vehicleColor;
    private LocalDateTime createdAt;
}
