package com.driver.controller;

import com.driver.dto.request.DriverRegisterRequest;
import com.driver.dto.request.LocationUpdateRequest;
import com.driver.dto.response.DriverResponse;
import com.driver.service.DriverService;
import com.transport.shared.annotation.SuccessMessage;
import com.transport.shared.enums.DriverStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
@Slf4j
public class DriverController {

    private final DriverService driverService;

    @PostMapping("/register/{userId}")
    @SuccessMessage(entity = "Driver", action = "registered")
    public DriverResponse register(@PathVariable Long userId,
                                   @Valid @RequestBody DriverRegisterRequest request) {
        return driverService.registerDriver(userId, request);
    }

    @GetMapping("/{id}")
    @SuccessMessage(entity = "Driver", action = "fetched")
    public DriverResponse getById(@PathVariable Long id) {
        return driverService.getDriverById(id);
    }

    @GetMapping("/user/{userId}")
    @SuccessMessage(entity = "Driver", action = "fetched")
    public DriverResponse getByUserId(@PathVariable Long userId) {
        return driverService.getDriverByUserId(userId);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = "Drivers", action = "fetched")
    public Page<DriverResponse> getAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return driverService.getAllDrivers(pageable);
    }

    @GetMapping("/available")
    @SuccessMessage(entity = "Drivers", action = "fetched")
    public List<DriverResponse> getAvailable() {
        return driverService.getAvailableDrivers();
    }

    @GetMapping("/nearby")
    @SuccessMessage(entity = "Drivers", action = "fetched")
    public List<DriverResponse> getNearby(@RequestParam Double latitude,
                                          @RequestParam Double longitude,
                                          @RequestParam(defaultValue = "10.0") Double radiusKm) {
        return driverService.getNearbyDrivers(latitude, longitude, radiusKm);
    }

    @PutMapping("/{id}/location")
    @SuccessMessage(entity = "Location", action = "updated")
    public DriverResponse updateLocation(@PathVariable Long id,
                                         @Valid @RequestBody LocationUpdateRequest request) {
        return driverService.updateLocation(id, request);
    }

    @PutMapping("/{id}/status")
    @SuccessMessage(entity = "Driver status", action = "updated")
    public DriverResponse updateStatus(@PathVariable Long id, @RequestParam DriverStatus status) {
        return driverService.updateStatus(id, status);
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = "Driver", action = "verified")
    public DriverResponse verify(@PathVariable Long id) {
        return driverService.verifyDriver(id);
    }

    @GetMapping("/stats/available-count")
    @SuccessMessage(entity = "Driver stats", action = "fetched")
    public Long countAvailable() {
        return driverService.countAvailableDrivers();
    }
}
