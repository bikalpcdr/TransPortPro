package com.payment.mapper;

import com.payment.dto.response.PaymentResponse;
import com.transport.shared.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "bookingId", source = "booking.id")
    @Mapping(target = "userId", source = "user.id")
    PaymentResponse toPaymentResponse(Payment payment);
}
