package com.matching.service;

import com.matching.dto.response.MatchResult;
import com.matching.dto.response.MatchResult;
import com.transport.shared.entity.Booking;
import com.transport.shared.entity.Driver;
import com.transport.shared.enums.BookingStatus;
import com.transport.shared.enums.DriverStatus;
import com.transport.shared.enums.DriverVerificationStatus;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.kafka.KafkaEventPublisher;
import com.transport.shared.repo.BookingRepository;
import com.transport.shared.repo.DriverRepository;
import com.transport.shared.utils.DistanceCalculator;
import com.transport.shared.model.Location;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchingService {

    private final DriverRepository driverRepository;
    private final BookingRepository bookingRepository;
    private final DistanceCalculator distanceCalculator;
    private final KafkaEventPublisher eventPublisher;

    private static final double SEARCH_RADIUS_KM = 15.0;
    // Scoring weights
    private static final double WEIGHT_DISTANCE = 0.5;
    private static final double WEIGHT_RATING = 0.3;
    private static final double WEIGHT_ACCEPTANCE = 0.2;

    public List<MatchResult> findMatchesForBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("Booking is not in PENDING state", "INVALID_STATUS");
        }

        List<Driver> nearbyDrivers = driverRepository.findNearbyAvailableDrivers(
                booking.getPickupLatitude(), booking.getPickupLongitude(),
                SEARCH_RADIUS_KM, DriverStatus.AVAILABLE, DriverVerificationStatus.VERIFIED);

        if (nearbyDrivers.isEmpty()) {
            log.warn("No available drivers found for booking: {}", bookingId);
            return List.of();
        }

        Location pickupLocation = new Location(null, null,
                booking.getPickupLatitude(), booking.getPickupLongitude(), null, null, null);

        return nearbyDrivers.stream()
                .map(driver -> scoreDriver(driver, pickupLocation))
                .sorted(Comparator.comparingDouble(MatchResult::getScore).reversed())
                .limit(5)
                .toList();
    }

    @Transactional
    public MatchResult autoAssignBestDriver(Long bookingId) {
        List<MatchResult> matches = findMatchesForBooking(bookingId);

        if (matches.isEmpty()) {
            throw new BusinessException("No available drivers found", "NO_DRIVERS_AVAILABLE");
        }

        MatchResult best = matches.getFirst();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        Driver driver = driverRepository.findById(best.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver", best.getDriverId()));

        booking.assignDriver(driver);
        driver.setStatus(DriverStatus.BUSY);
        driver.setCurrentBookingId(bookingId);

        bookingRepository.save(booking);
        driverRepository.save(driver);

        publishMatchEvent(bookingId, best);
        log.info("Auto-assigned driver {} to booking {}", best.getDriverId(), bookingId);
        return best;
    }

    private MatchResult scoreDriver(Driver driver, Location pickupLocation) {
        Location driverLocation = new Location(null, null,
                driver.getCurrentLatitude(), driver.getCurrentLongitude(), null, null, null);

        double distanceKm = distanceCalculator.calculateDistance(driverLocation, pickupLocation);
        double arrivalMinutes = distanceCalculator.calculateEstimatedTime(distanceKm, 40.0);

        // Normalize distance score (closer = higher score, max 15km)
        double distanceScore = Math.max(0, 1.0 - (distanceKm / SEARCH_RADIUS_KM));
        double ratingScore = driver.getRating() / 5.0;
        double acceptanceScore = driver.getAcceptanceRate() / 100.0;

        double totalScore = (distanceScore * WEIGHT_DISTANCE)
                + (ratingScore * WEIGHT_RATING)
                + (acceptanceScore * WEIGHT_ACCEPTANCE);

        return MatchResult.builder()
                .driverId(driver.getId())
                .driverName(driver.getUser().getFullName())
                .driverPhone(driver.getUser().getPhone())
                .rating(driver.getRating())
                .distanceKm(distanceKm)
                .estimatedArrivalMinutes(arrivalMinutes)
                .vehicleType(driver.getVehicle().getType().name())
                .vehicleRegistration(driver.getVehicle().getRegistrationNumber())
                .vehicleCapacityKg(driver.getVehicle().getCapacityKg())
                .score(totalScore)
                .build();
    }

    private void publishMatchEvent(Long bookingId, MatchResult match) {
        eventPublisher.publish("transport.matching.event", bookingId.toString(), "DRIVER_MATCHED", Map.of(
                "bookingId", bookingId,
                "driverId", match.getDriverId(),
                "estimatedArrivalMinutes", match.getEstimatedArrivalMinutes()
        ));
    }
}
