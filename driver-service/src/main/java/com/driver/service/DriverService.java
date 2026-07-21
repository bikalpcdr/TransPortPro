package com.driver.service;

import com.driver.dto.request.DriverRegisterRequest;
import com.driver.dto.request.LocationUpdateRequest;
import com.driver.dto.response.DriverResponse;
import com.driver.event.DriverEventPublisher;
import com.driver.mapper.DriverMapper;
import com.transport.shared.entity.Driver;
import com.transport.shared.entity.User;
import com.transport.shared.entity.Vehicle;
import com.transport.shared.enums.DriverStatus;
import com.transport.shared.enums.DriverVerificationStatus;
import com.transport.shared.enums.UserRole;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.repo.DriverRepository;
import com.transport.shared.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final DriverMapper driverMapper;
    private final DriverEventPublisher eventPublisher;

    @Transactional
    public DriverResponse registerDriver(Long userId, DriverRegisterRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (driverRepository.findByUserId(userId).isPresent()) {
            throw new BusinessException("Driver profile already exists for this user", "DRIVER_EXISTS");
        }

        if (driverRepository.findByDriverLicenseNumber(request.getDriverLicenseNumber()).isPresent()) {
            throw new BusinessException("License number already registered", "LICENSE_EXISTS");
        }

        Vehicle vehicle = Vehicle.builder()
                .type(request.getVehicleType())
                .registrationNumber(request.getVehicleRegistration())
                .capacityKg(request.getVehicleCapacityKg())
                .length(request.getVehicleLength())
                .width(request.getVehicleWidth())
                .height(request.getVehicleHeight())
                .fuelType(request.getFuelType())
                .insuranceValidTill(request.getInsuranceValidTill())
                .fitnessValidTill(request.getFitnessValidTill())
                .model(request.getVehicleModel())
                .year(request.getVehicleYear())
                .color(request.getVehicleColor())
                .photoUrl(request.getVehiclePhotoUrl())
                .hasGPS(true)
                .build();

        Driver driver = Driver.builder()
                .user(user)
                .driverLicenseNumber(request.getDriverLicenseNumber())
                .licenseExpiryDate(request.getLicenseExpiryDate())
                .vehicle(vehicle)
                .status(DriverStatus.OFFLINE)
                .verificationStatus(DriverVerificationStatus.PENDING)
                .build();

        driver = driverRepository.save(driver);

        // Update user role to DRIVER
        user.setRole(UserRole.DRIVER);
        userRepository.save(user);

        eventPublisher.publishDriverRegistered(driver.getId(), user.getEmail());
        log.info("Driver registered: {}", driver.getId());
        return driverMapper.toDriverResponse(driver);
    }

    @Cacheable(value = "drivers", key = "#id")
    public DriverResponse getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", id));
        return driverMapper.toDriverResponse(driver);
    }

    @Cacheable(value = "drivers", key = "'user_' + #userId")
    public DriverResponse getDriverByUserId(Long userId) {
        Driver driver = driverRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", "userId", userId.toString()));
        return driverMapper.toDriverResponse(driver);
    }

    public Page<DriverResponse> getAllDrivers(Pageable pageable) {
        return driverRepository.findAll(pageable).map(driverMapper::toDriverResponse);
    }

    public List<DriverResponse> getAvailableDrivers() {
        return driverRepository
                .findByStatusAndVerificationStatus(DriverStatus.AVAILABLE, DriverVerificationStatus.VERIFIED)
                .stream().map(driverMapper::toDriverResponse).toList();
    }

    public List<DriverResponse> getNearbyDrivers(Double latitude, Double longitude, Double radiusKm) {
        return driverRepository
                .findNearbyAvailableDrivers(latitude, longitude, radiusKm,
                        DriverStatus.AVAILABLE, DriverVerificationStatus.VERIFIED)
                .stream().map(driverMapper::toDriverResponse).toList();
    }

    @Transactional
    @CacheEvict(value = "drivers", key = "#driverId")
    public DriverResponse updateLocation(Long driverId, LocationUpdateRequest request) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));

        driver.updateLocation(request.getLatitude(), request.getLongitude());
        driver = driverRepository.save(driver);

        eventPublisher.publishDriverLocation(driverId, request.getLatitude(),
                request.getLongitude(), driver.getStatus().name());

        return driverMapper.toDriverResponse(driver);
    }

    @Transactional
    @CacheEvict(value = "drivers", key = "#driverId")
    public DriverResponse updateStatus(Long driverId, DriverStatus status) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));
        driver.setStatus(status);
        driver.setLastActiveTime(java.time.LocalDateTime.now());
        return driverMapper.toDriverResponse(driverRepository.save(driver));
    }

    @Transactional
    @CacheEvict(value = "drivers", key = "#driverId")
    public DriverResponse verifyDriver(Long driverId) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));
        driver.setVerificationStatus(DriverVerificationStatus.VERIFIED);
        driver.setLicenseVerified(true);
        driver = driverRepository.save(driver);
        eventPublisher.publishDriverVerified(driverId);
        return driverMapper.toDriverResponse(driver);
    }

    @Transactional
    public void updateRating(Long driverId, Double rating) {
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));
        driver.updateRating(rating);
        driverRepository.save(driver);
    }

    public Long countAvailableDrivers() {
        return driverRepository.countAvailableDrivers();
    }
}
