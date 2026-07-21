package com.transport.shared.entity;

import com.transport.shared.enums.FuelType;
import com.transport.shared.enums.VehicleType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Embeddable
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    @Column(name = "vehicle_type")
    private VehicleType type;

    @Column(name = "vehicle_registration", unique = true)
    private String registrationNumber;

    @Column(name = "vehicle_capacity_kg")
    private Double capacityKg;

    @Column(name = "vehicle_length_ft")
    private Double length;

    @Column(name = "vehicle_width_ft")
    private Double width;

    @Column(name = "vehicle_height_ft")
    private Double height;

    @Column(name = "vehicle_fuel_type")
    private FuelType fuelType;

    @Column(name = "vehicle_insurance_valid_till")
    private String insuranceValidTill;

    @Column(name = "vehicle_fitness_valid_till")
    private String fitnessValidTill;

    @Column(name = "vehicle_model")
    private String model;

    @Column(name = "vehicle_year")
    private Integer year;

    @Column(name = "vehicle_color")
    private String color;

    @Column(name = "has_ac")
    private Boolean hasAC = false;

    @Column(name = "has_gps")
    private Boolean hasGPS = true;

    @Column(name = "photo_url")
    private String photoUrl;
}
