package com.transport.shared.repo;

import com.transport.shared.entity.UserDevice;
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
public interface UserDeviceRepository extends JpaRepository<UserDevice, Long> {
    List<UserDevice> findByUserId(Long userId);

    List<UserDevice> findByUserIdAndIsActiveTrue(Long userId);

    Optional<UserDevice> findByDeviceToken(String deviceToken);

    @Modifying
    @Transactional
    @Query("UPDATE UserDevice d SET d.isActive = false WHERE d.user.id = :userId")
    void deactivateAllDevicesForUser(@Param("userId") Long userId);

    void deleteByUserId(Long userId);
}
