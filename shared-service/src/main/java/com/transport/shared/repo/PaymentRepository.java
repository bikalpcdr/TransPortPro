package com.transport.shared.repo;

import com.transport.shared.entity.Payment;
import com.transport.shared.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBookingId(Long bookingId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByUserId(Long userId);

    List<Payment> findByStatus(PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.status = 'PROCESSING' AND p.paymentInitiatedAt < :timeout")
    List<Payment> findStuckPayments(@Param("timeout") LocalDateTime timeout);

    @Modifying
    @Transactional
    @Query("UPDATE Payment p SET p.status = :status WHERE p.id = :paymentId")
    int updatePaymentStatus(@Param("paymentId") Long paymentId, @Param("status") PaymentStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Payment p SET p.transactionId = :transactionId, p.status = :status WHERE p.id = :paymentId")
    int updateTransactionDetails(@Param("paymentId") Long paymentId,
                                 @Param("transactionId") String transactionId,
                                 @Param("status") PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'PAID' AND p.paymentCompletedAt >= :date")
    Double sumCollectedAmountSince(@Param("date") LocalDateTime date);

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.status = 'PAID' AND p.paymentCompletedAt >= :date")
    Long countSuccessfulPaymentsSince(@Param("date") LocalDateTime date);
}
