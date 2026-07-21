package com.booking.mapper;

import com.booking.dto.response.BookingResponse;
import com.transport.shared.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookingMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "driverId", source = "driver.id")
    BookingResponse toBookingResponse(Booking booking);
}
