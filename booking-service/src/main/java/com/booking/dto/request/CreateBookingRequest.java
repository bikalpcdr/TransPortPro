package com.booking.dto.request;

import com.transport.shared.enums.BookingPriority;
import com.transport.shared.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateBookingRequest {
    @NotBlank(message = "Goods description is required")
    private String goodsDescription;

    private String goodsCategory;
    private Double weightKg;
    private Integer quantity = 1;
    private Boolean isFragile = false;
    private Boolean isFlammable = false;
    private Boolean requiresColdStorage = false;
    private String specialInstructions;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull(message = "Pickup latitude is required")
    private Double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    private Double pickupLongitude;

    private String pickupLandmark;
    private String pickupContactName;
    private String pickupContactPhone;
    private LocalDateTime pickupWindowStart;
    private LocalDateTime pickupWindowEnd;

    @NotBlank(message = "Drop address is required")
    private String dropAddress;

    @NotNull(message = "Drop latitude is required")
    private Double dropLatitude;

    @NotNull(message = "Drop longitude is required")
    private Double dropLongitude;

    private String dropLandmark;
    private String dropContactName;
    private String dropContactPhone;
    private LocalDateTime deliveryWindowStart;
    private LocalDateTime deliveryWindowEnd;

    private BookingPriority priority = BookingPriority.NORMAL;
    private PaymentMethod paymentMethod;
}
