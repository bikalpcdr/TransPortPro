package com.transport.shared.entity;

import com.transport.shared.enums.BackgroundCheckStatus;
import com.transport.shared.enums.DriverStatus;
import com.transport.shared.enums.DriverVerificationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Entity
@Table(name = "drivers")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Driver extends BaseEntity{
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "driver_license_number", nullable = false, unique = true)
    private String driverLicenseNumber;

    @Column(name = "license_expiry_date", nullable = false)
    private LocalDateTime licenseExpiryDate;

    @Column(name = "license_verified")
    private Boolean licenseVerified = false;

    @Column(name = "verification_status")
    @Enumerated(EnumType.STRING)
    private DriverVerificationStatus verificationStatus = DriverVerificationStatus.PENDING;

    @Column(name = "current_latitude")
    private Double currentLatitude;

    @Column(name = "current_longitude")
    private Double currentLongitude;

    @Column(name = "last_location_update")
    private LocalDateTime lastLocationUpdate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DriverStatus status = DriverStatus.OFFLINE;

    @Column(name = "total_deliveries")
    private Integer totalDeliveries = 0;

    @Column(name = "total_earnings")
    private Double totalEarnings = 0.0;

    @Column(name = "rating")
    private Double rating = 0.0;

    @Column(name = "total_ratings")
    private Integer totalRatings = 0;

    @Column(name = "acceptance_rate")
    private Double acceptanceRate = 100.0;

    @Column(name = "completion_rate")
    private Double completionRate = 100.0;

    @Column(name = "current_booking_id")
    private Long currentBookingId;

    @Column(name = "last_active_time")
    private LocalDateTime lastActiveTime;

    @Embedded
    private Vehicle vehicle;

    @Column(name = "document_verification_docs")
    private String verificationDocuments; // JSON array of document URLs

    @Column(name = "background_check_status")
    @Enumerated(EnumType.STRING)
    private BackgroundCheckStatus backgroundCheckStatus = BackgroundCheckStatus.NOT_STARTED;

    // Helper methods
    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE && verificationStatus == DriverVerificationStatus.VERIFIED;
    }

    public boolean isOnline() {
        return status == DriverStatus.AVAILABLE || status == DriverStatus.BUSY;
    }

    public void updateLocation(Double latitude, Double longitude) {
        this.currentLatitude = latitude;
        this.currentLongitude = longitude;
        this.lastLocationUpdate = LocalDateTime.now();
    }

    public void incrementDeliveries() {
        this.totalDeliveries++;
    }

    public void addEarnings(Double amount) {
        this.totalEarnings += amount;
    }

    public void updateRating(Double newRating) {
        if (this.rating == 0) {
            this.rating = newRating;
        } else {
            this.rating = (this.rating * this.totalRatings + newRating) / (this.totalRatings + 1);
        }
        this.totalRatings++;
    }
}
