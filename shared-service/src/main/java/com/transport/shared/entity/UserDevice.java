package com.transport.shared.entity;

import com.transport.shared.enums.DeviceType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@Entity
@Table(name = "user_devices")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserDevice extends BaseEntity{
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 255)
    private String deviceToken;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private DeviceType deviceType;

    @Column(length = 100)
    private String deviceId;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;
}
