package com.transport.shared.entity;

import com.transport.shared.enums.BookingPriority;
import com.transport.shared.enums.BookingStatus;
import com.transport.shared.enums.PaymentMethod;
import com.transport.shared.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Entity
@Table(name = "bookings")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Booking extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @Column(name = "goods_description", nullable = false)
    private String goodsDescription;

    @Column(name = "goods_category")
    private String goodsCategory; // ELECTRONICS, FOOD, FURNITURE, DOCUMENTS, etc.

    @Column(name = "weight_kg")
    private Double weightKg;

    @Column(name = "quantity")
    private Integer quantity = 1;

    @Column(name = "is_fragile")
    private Boolean isFragile = false;

    @Column(name = "is_flammable")
    private Boolean isFlammable = false;

    @Column(name = "requires_cold_storage")
    private Boolean requiresColdStorage = false;

    @Column(name = "special_instructions")
    private String specialInstructions;

    @Column(name = "pickup_address", nullable = false)
    private String pickupAddress;

    @Column(name = "pickup_latitude", nullable = false)
    private Double pickupLatitude;

    @Column(name = "pickup_longitude", nullable = false)
    private Double pickupLongitude;

    @Column(name = "pickup_landmark")
    private String pickupLandmark;

    @Column(name = "pickup_contact_name")
    private String pickupContactName;

    @Column(name = "pickup_contact_phone")
    private String pickupContactPhone;

    @Column(name = "pickup_window_start")
    private LocalDateTime pickupWindowStart;

    @Column(name = "pickup_window_end")
    private LocalDateTime pickupWindowEnd;

    @Column(name = "drop_address", nullable = false)
    private String dropAddress;

    @Column(name = "drop_latitude", nullable = false)
    private Double dropLatitude;

    @Column(name = "drop_longitude", nullable = false)
    private Double dropLongitude;

    @Column(name = "drop_landmark")
    private String dropLandmark;

    @Column(name = "drop_contact_name")
    private String dropContactName;

    @Column(name = "drop_contact_phone")
    private String dropContactPhone;

    @Column(name = "delivery_window_start")
    private LocalDateTime deliveryWindowStart;

    @Column(name = "delivery_window_end")
    private LocalDateTime deliveryWindowEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "estimated_distance_km")
    private Double estimatedDistanceKm;

    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDurationMinutes;

    @Column(name = "estimated_price")
    private Double estimatedPrice;

    @Column(name = "final_price")
    private Double finalPrice;

    @Column(name = "distance_traveled_km")
    private Double distanceTraveledKm;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "actual_pickup_time")
    private LocalDateTime actualPickupTime;

    @Column(name = "actual_delivery_time")
    private LocalDateTime actualDeliveryTime;

    @Column(name = "driver_assigned_at")
    private LocalDateTime driverAssignedAt;

    @Column(name = "driver_arrived_at_pickup")
    private LocalDateTime driverArrivedAtPickup;

    @Column(name = "loading_completed_at")
    private LocalDateTime loadingCompletedAt;

    @Column(name = "transit_started_at")
    private LocalDateTime transitStartedAt;

    @Column(name = "arrived_at_destination_at")
    private LocalDateTime arrivedAtDestinationAt;

    @Column(name = "unloading_completed_at")
    private LocalDateTime unloadingCompletedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "cancelled_by")
    private String cancelledBy; // USER, DRIVER, SYSTEM

    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private BookingPriority priority = BookingPriority.NORMAL;

    @Column(name = "payment_status")
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_method")
    private PaymentMethod paymentMethod; // UPI, CARD, NET_BANKING, COD

    @Column(name = "otp")
    private String otp;

    @Column(name = "otp_verified")
    private Boolean otpVerified = false;

    @Column(name = "user_rating")
    private Integer userRating; // 1-5

    @Column(name = "user_review")
    private String userReview;

    @Column(name = "driver_rating")
    private Integer driverRating; // 1-5

    @Column(name = "driver_review")
    private String driverReview;

    @Column(name = "tracking_url")
    private String trackingUrl;

    // Helper methods
    public boolean isActive() {
        return status != BookingStatus.CANCELLED_BY_USER &&
                status != BookingStatus.CANCELLED_BY_DRIVER &&
                status != BookingStatus.CANCELLED_BY_SYSTEM &&
                status != BookingStatus.COMPLETED;
    }

    public boolean isCompleted() {
        return status == BookingStatus.COMPLETED;
    }

    public boolean isCancelled() {
        return status == BookingStatus.CANCELLED_BY_USER ||
                status == BookingStatus.CANCELLED_BY_DRIVER ||
                status == BookingStatus.CANCELLED_BY_SYSTEM;
    }

    public void assignDriver(Driver driver) {
        this.driver = driver;
        this.status = BookingStatus.DRIVER_ASSIGNED;
        this.driverAssignedAt = LocalDateTime.now();
    }

    public void startTransit() {
        this.status = BookingStatus.IN_TRANSIT;
        this.transitStartedAt = LocalDateTime.now();
    }

    public void completeDelivery() {
        this.status = BookingStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        this.paymentStatus = PaymentStatus.PAID;
    }

    public void cancel(String reason, String cancelledBy) {
        this.status = BookingStatus.CANCELLED_BY_SYSTEM;
        this.cancelledAt = LocalDateTime.now();
        this.cancellationReason = reason;
        this.cancelledBy = cancelledBy;
    }
}
