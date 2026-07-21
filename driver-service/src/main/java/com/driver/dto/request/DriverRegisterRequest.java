package com.driver.dto.request;

import com.transport.shared.enums.FuelType;
import com.transport.shared.enums.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DriverRegisterRequest {
    @NotBlank(message = "License number is required")
    private String driverLicenseNumber;

    @NotNull(message = "License expiry date is required")
    private LocalDateTime licenseExpiryDate;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType;

    @NotBlank(message = "Vehicle registration is required")
    private String vehicleRegistration;

    @NotNull(message = "Vehicle capacity is required")
    private Double vehicleCapacityKg;

    private Double vehicleLength;
    private Double vehicleWidth;
    private Double vehicleHeight;

    @NotNull(message = "Fuel type is required")
    private FuelType fuelType;

    @NotBlank(message = "Insurance validity is required")
    private String insuranceValidTill;

    @NotBlank(message = "Fitness validity is required")
    private String fitnessValidTill;

    private String vehicleModel;
    private Integer vehicleYear;
    private String vehicleColor;
    private String vehiclePhotoUrl;
}
