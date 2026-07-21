package com.booking.dto.response;

import com.transport.shared.enums.BookingPriority;
import com.transport.shared.enums.BookingStatus;
import com.transport.shared.enums.PaymentMethod;
import com.transport.shared.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private Long userId;
    private Long driverId;
    private String goodsDescription;
    private String goodsCategory;
    private Double weightKg;
    private Integer quantity;
    private Boolean isFragile;
    private String pickupAddress;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String dropAddress;
    private Double dropLatitude;
    private Double dropLongitude;
    private BookingStatus status;
    private BookingPriority priority;
    private Double estimatedDistanceKm;
    private Integer estimatedDurationMinutes;
    private Double estimatedPrice;
    private Double finalPrice;
    private PaymentStatus paymentStatus;
    private PaymentMethod paymentMethod;
    private String otp;
    private Integer userRating;
    private Integer driverRating;
    private String trackingUrl;
    private LocalDateTime driverAssignedAt;
    private LocalDateTime actualPickupTime;
    private LocalDateTime actualDeliveryTime;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
