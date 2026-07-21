package com.user.service;

import com.transport.shared.dto.request.UpdateProfileRequest;
import com.transport.shared.dto.response.UserResponse;
import com.transport.shared.entity.User;
import com.transport.shared.enums.UserRole;
import com.transport.shared.enums.UserStatus;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.exception.ResourceNotFoundException;
import com.transport.shared.repo.UserRepository;
import com.user.event.UserEventPublisher;
import com.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final UserEventPublisher eventPublisher;

    @Cacheable(value = "users", key = "#id")
    public UserResponse getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return userMapper.toUserResponse(user);
    }

    @Cacheable(value = "users", key = "#email")
    public UserResponse getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toUserResponse(user);
    }

    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.info("Fetching all users with pagination");
        return userRepository.findAll(pageable)
                .map(userMapper::toUserResponse);
    }

    public List<UserResponse> getUsersByRole(UserRole role) {
        log.info("Fetching users with role: {}", role);
        return userRepository.findByRole(role).stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    public List<UserResponse> getActiveUsers() {
        log.info("Fetching active users");
        return userRepository.findAllByStatus(UserStatus.ACTIVE).stream()
                .map(userMapper::toUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public UserResponse updateProfile(Long id, UpdateProfileRequest request) {
        log.info("Updating profile for user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getProfilePicture() != null) {
            user.setProfilePicture(request.getProfilePicture());
        }
        if (request.getPreferredLanguage() != null) {
            user.setPreferredLanguage(request.getPreferredLanguage());
        }
        if (request.getNotificationPreferences() != null) {
            user.setNotificationPreferences(request.getNotificationPreferences());
        }

        user = userRepository.save(user);
        eventPublisher.publishUserProfileUpdatedEvent(user);

        return userMapper.toUserResponse(user);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void changePassword(Long id, String oldPassword, String newPassword) {
        log.info("Changing password for user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Verify old password
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("Invalid old password", "INVALID_PASSWORD");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password changed successfully for user: {}", id);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void updateUserStatus(Long id, UserStatus status) {
        log.info("Updating user status: {} -> {}", id, status);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        user.setStatus(status);
        userRepository.save(user);
        log.info("User status updated successfully: {}", id);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        log.info("Soft deleting user: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        user.setIsDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setStatus(UserStatus.DELETED);
        userRepository.save(user);
        log.info("User soft deleted: {}", id);
    }

    public Long countActiveUsers() {
        return (long) userRepository.findAllByStatus(UserStatus.ACTIVE).size();
    }

    public Long countNewUsers(LocalDateTime startDate, LocalDateTime endDate) {
        return userRepository.countNewUsersBetweenDates(startDate, endDate);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }
}
