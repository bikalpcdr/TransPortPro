package com.tracking.controller;

import com.tracking.dto.request.TrackingUpdateRequest;
import com.tracking.service.TrackingService;
import com.transport.shared.annotation.SuccessMessage;
import com.tracking.entity.Tracking;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping("/booking/{bookingId}/driver/{driverId}")
    @SuccessMessage(entity = "Location", action = "updated")
    public Tracking updateLocation(@PathVariable Long bookingId,
                                   @PathVariable Long driverId,
                                   @Valid @RequestBody TrackingUpdateRequest request) {
        return trackingService.updateLocation(bookingId, driverId, request);
    }

    @GetMapping("/booking/{bookingId}/latest")
    @SuccessMessage(entity = "Location", action = "fetched")
    public Tracking getLatest(@PathVariable Long bookingId) {
        return trackingService.getLatestLocation(bookingId);
    }

    @GetMapping("/booking/{bookingId}/history")
    @SuccessMessage(entity = "Tracking history", action = "fetched")
    public List<Tracking> getHistory(@PathVariable Long bookingId) {
        return trackingService.getTrackingHistory(bookingId);
    }

    @GetMapping("/booking/{bookingId}/recent")
    @SuccessMessage(entity = "Recent tracking", action = "fetched")
    public List<Tracking> getRecent(@PathVariable Long bookingId,
                                    @RequestParam(defaultValue = "30") int minutes) {
        return trackingService.getRecentTracking(bookingId, minutes);
    }

    @GetMapping("/driver/{driverId}/latest")
    @SuccessMessage(entity = "Driver location", action = "fetched")
    public Tracking getDriverLatest(@PathVariable Long driverId) {
        return trackingService.getDriverLatestLocation(driverId);
    }
}
