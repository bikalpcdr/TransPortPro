package com.driver.mapper;

import com.driver.dto.response.DriverResponse;
import com.transport.shared.entity.Driver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DriverMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "vehicleType", source = "vehicle.type")
    @Mapping(target = "vehicleRegistration", source = "vehicle.registrationNumber")
    @Mapping(target = "vehicleCapacityKg", source = "vehicle.capacityKg")
    @Mapping(target = "fuelType", source = "vehicle.fuelType")
    @Mapping(target = "vehicleModel", source = "vehicle.model")
    @Mapping(target = "vehicleColor", source = "vehicle.color")
    DriverResponse toDriverResponse(Driver driver);
}
