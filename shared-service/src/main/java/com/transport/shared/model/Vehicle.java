package com.transport.shared.model;

import com.transport.shared.enums.FuelType;
import com.transport.shared.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/20
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    private VehicleType type; // TRUCK, MINI_TRUCK, PICKUP, TEMPO
    private String registrationNumber;
    private Double capacityKg;
    private Double length; // in feet
    private Double width; // in feet
    private Double height; // in feet
    private FuelType fuelType; // DIESEL, PETROL, CNG, ELECTRIC
    private String insuranceValidTill;
}
