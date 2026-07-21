package com.transport.shared.repo;

import com.transport.shared.entity.Booking;
import com.transport.shared.enums.BookingPriority;
import com.transport.shared.enums.BookingStatus;
import com.transport.shared.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);

    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);

    List<Booking> findByDriverId(Long driverId);

    List<Booking> findByDriverIdAndStatus(Long driverId, BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.priority = :priority")
    List<Booking> findByStatusAndPriority(@Param("status") BookingStatus status,
                                          @Param("priority") BookingPriority priority);

    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' ORDER BY b.priority DESC, b.createdAt ASC")
    List<Booking> findPendingBookings();

    @Query("SELECT b FROM Booking b WHERE b.driver.id = :driverId AND b.status IN :statuses")
    List<Booking> findByDriverIdAndStatusIn(@Param("driverId") Long driverId,
                                            @Param("statuses") List<BookingStatus> statuses);

    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.createdAt BETWEEN :startDate AND :endDate")
    List<Booking> findUserBookingsBetweenDates(@Param("userId") Long userId,
                                               @Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);

    @Query("SELECT b FROM Booking b WHERE b.status = 'COMPLETED' AND b.completedAt BETWEEN :startDate AND :endDate")
    List<Booking> findCompletedBookingsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                    @Param("endDate") LocalDateTime endDate);

    @Modifying
    @Transactional
    @Query("UPDATE Booking b SET b.status = :status WHERE b.id = :bookingId")
    int updateBookingStatus(@Param("bookingId") Long bookingId, @Param("status") BookingStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Booking b SET b.paymentStatus = :paymentStatus WHERE b.id = :bookingId")
    void updatePaymentStatus(@Param("bookingId") Long bookingId,
                             @Param("paymentStatus") PaymentStatus paymentStatus);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'COMPLETED' AND b.completedAt >= :date")
    Long countCompletedBookingsSince(@Param("date") LocalDateTime date);

    @Query("SELECT COALESCE(SUM(b.finalPrice), 0) FROM Booking b WHERE b.status = 'COMPLETED' AND b.completedAt >= :date")
    Double sumRevenueSince(@Param("date") LocalDateTime date);

    @Query("SELECT AVG(b.userRating) FROM Booking b WHERE b.userRating IS NOT NULL AND b.driver.id = :driverId")
    Double getAverageDriverRating(@Param("driverId") Long driverId);

    @Query("SELECT AVG(b.driverRating) FROM Booking b WHERE b.driverRating IS NOT NULL AND b.user.id = :userId")
    Double getAverageUserRating(@Param("userId") Long userId);

    List<Booking> findByStatusInAndCreatedAtBefore(List<BookingStatus> statuses, LocalDateTime date);

    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
