package com.booking.controller;

import com.booking.dto.request.CreateBookingRequest;
import com.booking.dto.request.RatingRequest;
import com.booking.dto.response.BookingResponse;
import com.booking.service.BookingService;
import com.transport.shared.annotation.SuccessMessage;
import com.transport.shared.enums.BookingStatus;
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
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/user/{userId}")
    @SuccessMessage(entity = "Booking", action = "created")
    public BookingResponse create(@PathVariable Long userId,
                                  @Valid @RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(userId, request);
    }

    @GetMapping("/{id}")
    @SuccessMessage(entity = "Booking", action = "fetched")
    public BookingResponse getById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @GetMapping("/user/{userId}")
    @SuccessMessage(entity = "Bookings", action = "fetched")
    public Page<BookingResponse> getUserBookings(
            @PathVariable Long userId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return bookingService.getUserBookings(userId, pageable);
    }

    @GetMapping("/driver/{driverId}")
    @SuccessMessage(entity = "Bookings", action = "fetched")
    public List<BookingResponse> getDriverBookings(@PathVariable Long driverId) {
        return bookingService.getDriverBookings(driverId);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = "Bookings", action = "fetched")
    public List<BookingResponse> getPending() {
        return bookingService.getPendingBookings();
    }

    @PutMapping("/{id}/assign-driver/{driverId}")
    @SuccessMessage(entity = "Driver", action = "assigned")
    public BookingResponse assignDriver(@PathVariable Long id, @PathVariable Long driverId) {
        return bookingService.assignDriver(id, driverId);
    }

    @PutMapping("/{id}/status")
    @SuccessMessage(entity = "Booking status", action = "updated")
    public BookingResponse updateStatus(@PathVariable Long id, @RequestParam BookingStatus status) {
        return bookingService.updateStatus(id, status);
    }

    @PutMapping("/{id}/cancel")
    @SuccessMessage(entity = "Booking", action = "cancelled")
    public BookingResponse cancel(@PathVariable Long id,
                                  @RequestParam String reason,
                                  @RequestParam(defaultValue = "USER") String cancelledBy) {
        return bookingService.cancelBooking(id, reason, cancelledBy);
    }

    @PostMapping("/{id}/rate-driver")
    @SuccessMessage(entity = "Driver rating", action = "submitted")
    public BookingResponse rateDriver(@PathVariable Long id,
                                      @Valid @RequestBody RatingRequest request) {
        return bookingService.rateDriver(id, request);
    }

    @PostMapping("/{id}/rate-user")
    @SuccessMessage(entity = "User rating", action = "submitted")
    public BookingResponse rateUser(@PathVariable Long id,
                                    @Valid @RequestBody RatingRequest request) {
        return bookingService.rateUser(id, request);
    }

    @GetMapping("/stats/completed-today")
    @SuccessMessage(entity = "Booking stats", action = "fetched")
    public Long countCompletedToday() {
        return bookingService.countCompletedToday();
    }

    @GetMapping("/stats/revenue-today")
    @SuccessMessage(entity = "Revenue stats", action = "fetched")
    public Double revenueToday() {
        return bookingService.sumRevenueToday();
    }
}
