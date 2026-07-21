package com.transport.shared.repo;

import com.transport.shared.entity.Driver;
import com.transport.shared.enums.DriverStatus;
import com.transport.shared.enums.DriverVerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUserId(Long userId);

    Optional<Driver> findByUserEmail(String email);

    Optional<Driver> findByDriverLicenseNumber(String licenseNumber);

    List<Driver> findByStatusAndVerificationStatus(DriverStatus status,
                                                   DriverVerificationStatus verificationStatus);

    @Query("SELECT d FROM Driver d WHERE d.status = :status AND d.verificationStatus = :verificationStatus " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(d.currentLatitude)) * " +
            "cos(radians(d.currentLongitude) - radians(:longitude)) + sin(radians(:latitude)) * " +
            "sin(radians(d.currentLatitude)))) < :radiusKm")
    List<Driver> findNearbyAvailableDrivers(@Param("latitude") Double latitude,
                                            @Param("longitude") Double longitude,
                                            @Param("radiusKm") Double radiusKm,
                                            @Param("status") DriverStatus status,
                                            @Param("verificationStatus") DriverVerificationStatus verificationStatus);

    @Query("SELECT d FROM Driver d WHERE d.status = :status AND d.verificationStatus = :verificationStatus")
    Page<Driver> findByStatusAndVerificationStatus(DriverStatus status,
                                                   DriverVerificationStatus verificationStatus,
                                                   Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE Driver d SET d.status = :status WHERE d.id = :driverId")
    int updateDriverStatus(@Param("driverId") Long driverId, @Param("status") DriverStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Driver d SET d.currentBookingId = :bookingId WHERE d.id = :driverId")
    void updateCurrentBooking(@Param("driverId") Long driverId, @Param("bookingId") Long bookingId);

    @Query("SELECT COUNT(d) FROM Driver d WHERE d.status = 'AVAILABLE' AND d.verificationStatus = 'VERIFIED'")
    Long countAvailableDrivers();

    @Query("SELECT AVG(d.rating) FROM Driver d WHERE d.verificationStatus = 'VERIFIED'")
    Double getAverageDriverRating();

    @Query("SELECT d FROM Driver d WHERE d.verificationStatus = 'PENDING'")
    List<Driver> findPendingVerificationDrivers();
}
