package com.tracking.repo;

import com.tracking.entity.Tracking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TrackingMongoRepository extends MongoRepository<Tracking, String> {

    List<Tracking> findByBookingIdOrderByTimestampDesc(Long bookingId);

    List<Tracking> findByDriverIdOrderByTimestampDesc(Long driverId);

    @Query(value = "{ 'bookingId': ?0 }", sort = "{ 'timestamp': -1 }")
    Optional<Tracking> findLatestByBookingId(Long bookingId);

    @Query(value = "{ 'driverId': ?0 }", sort = "{ 'timestamp': -1 }")
    Optional<Tracking> findLatestByDriverId(Long driverId);

    @Query("{ 'bookingId': ?0, 'timestamp': { $gte: ?1 } }")
    List<Tracking> findRecentByBookingId(Long bookingId, LocalDateTime since);

    void deleteByBookingId(Long bookingId);
}
