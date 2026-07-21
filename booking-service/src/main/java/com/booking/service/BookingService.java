package com.booking.service;

import com.booking.dto.request.CreateBookingRequest;
import com.booking.dto.request.RatingRequest;
import com.booking.dto.response.BookingResponse;
import com.booking.event.BookingEventPublisher;
import com.booking.mapper.BookingMapper;
import com.transport.shared.entity.Booking;
import com.transport.shared.entity.Driver;
import com.transport.shared.entity.User;
import com.transport.shared.enums.BookingStatus;
import com.transport.shared.enums.PaymentStatus;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.repo.BookingRepository;
import com.transport.shared.repo.DriverRepository;
import com.transport.shared.repo.UserRepository;
import com.transport.shared.utils.DistanceCalculator;
import com.transport.shared.model.Location;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final BookingMapper bookingMapper;
    private final BookingEventPublisher eventPublisher;
    private final DistanceCalculator distanceCalculator;

    private static final double BASE_FARE = 50.0;
    private static final double PRICE_PER_KM = 15.0;

    @Transactional
    public BookingResponse createBooking(Long userId, CreateBookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Location pickup = new Location(request.getPickupAddress(), request.getPickupLandmark(),
                request.getPickupLatitude(), request.getPickupLongitude(), null, null, null);
        Location drop = new Location(request.getDropAddress(), request.getDropLandmark(),
                request.getDropLatitude(), request.getDropLongitude(), null, null, null);

        double distanceKm = distanceCalculator.calculateDistance(pickup, drop);
        double estimatedPrice = BASE_FARE + (distanceKm * PRICE_PER_KM);
        int estimatedMinutes = (int) distanceCalculator.calculateEstimatedTime(distanceKm, 40.0);

        Booking booking = Booking.builder()
                .user(user)
                .goodsDescription(request.getGoodsDescription())
                .goodsCategory(request.getGoodsCategory())
                .weightKg(request.getWeightKg())
                .quantity(request.getQuantity())
                .isFragile(request.getIsFragile())
                .isFlammable(request.getIsFlammable())
                .requiresColdStorage(request.getRequiresColdStorage())
                .specialInstructions(request.getSpecialInstructions())
                .pickupAddress(request.getPickupAddress())
                .pickupLatitude(request.getPickupLatitude())
                .pickupLongitude(request.getPickupLongitude())
                .pickupLandmark(request.getPickupLandmark())
                .pickupContactName(request.getPickupContactName())
                .pickupContactPhone(request.getPickupContactPhone())
                .pickupWindowStart(request.getPickupWindowStart())
                .pickupWindowEnd(request.getPickupWindowEnd())
                .dropAddress(request.getDropAddress())
                .dropLatitude(request.getDropLatitude())
                .dropLongitude(request.getDropLongitude())
                .dropLandmark(request.getDropLandmark())
                .dropContactName(request.getDropContactName())
                .dropContactPhone(request.getDropContactPhone())
                .deliveryWindowStart(request.getDeliveryWindowStart())
                .deliveryWindowEnd(request.getDeliveryWindowEnd())
                .priority(request.getPriority())
                .paymentMethod(request.getPaymentMethod())
                .estimatedDistanceKm(distanceKm)
                .estimatedDurationMinutes(estimatedMinutes)
                .estimatedPrice(estimatedPrice)
                .status(BookingStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .otp(generateOtp())
                .build();

        booking = bookingRepository.save(booking);
        eventPublisher.publishBookingCreated(booking);
        log.info("Booking created: {}", booking.getId());
        return bookingMapper.toBookingResponse(booking);
    }

    public BookingResponse getBookingById(Long id) {
        return bookingMapper.toBookingResponse(
                bookingRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Booking", id)));
    }

    public Page<BookingResponse> getUserBookings(Long userId, Pageable pageable) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(bookingMapper::toBookingResponse);
    }

    public List<BookingResponse> getDriverBookings(Long driverId) {
        return bookingRepository.findByDriverId(driverId)
                .stream().map(bookingMapper::toBookingResponse).toList();
    }

    public List<BookingResponse> getPendingBookings() {
        return bookingRepository.findPendingBookings()
                .stream().map(bookingMapper::toBookingResponse).toList();
    }

    @Transactional
    public BookingResponse assignDriver(Long bookingId, Long driverId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BusinessException("Booking is not in PENDING state", "INVALID_STATUS");
        }

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));

        booking.assignDriver(driver);
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse updateStatus(Long bookingId, BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        switch (status) {
            case IN_TRANSIT -> booking.startTransit();
            case COMPLETED -> {
                booking.completeDelivery();
                eventPublisher.publishBookingCompleted(booking);
            }
            default -> booking.setStatus(status);
        }

        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String reason, String cancelledBy) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (!booking.isActive()) {
            throw new BusinessException("Booking cannot be cancelled", "INVALID_STATUS");
        }

        booking.cancel(reason, cancelledBy);
        eventPublisher.publishBookingCancelled(bookingId, reason);
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse rateDriver(Long bookingId, RatingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        if (!booking.isCompleted()) {
            throw new BusinessException("Booking is not completed", "INVALID_STATUS");
        }

        booking.setUserRating(request.getRating());
        booking.setUserReview(request.getReview());
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse rateUser(Long bookingId, RatingRequest request) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));

        booking.setDriverRating(request.getRating());
        booking.setDriverReview(request.getReview());
        return bookingMapper.toBookingResponse(bookingRepository.save(booking));
    }

    public Long countCompletedToday() {
        return bookingRepository.countCompletedBookingsSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    public Double sumRevenueToday() {
        return bookingRepository.sumRevenueSince(
                LocalDateTime.now().toLocalDate().atStartOfDay());
    }

    private String generateOtp() {
        return String.format("%06d", new Random().nextInt(999999));
    }
}
