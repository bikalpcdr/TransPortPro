package com.user.service;

import com.transport.shared.dto.request.LoginRequest;
import com.transport.shared.dto.request.RegisterRequest;
import com.transport.shared.dto.response.AuthResponse;
import com.transport.shared.dto.response.UserResponse;
import com.transport.shared.entity.User;
import com.transport.shared.entity.UserDevice;
import com.transport.shared.enums.DeviceType;
import com.transport.shared.enums.UserRole;
import com.transport.shared.enums.UserStatus;
import com.transport.shared.exception.BusinessException;
import com.transport.shared.repo.UserDeviceRepository;
import com.transport.shared.repo.UserRepository;
import com.user.event.UserEventPublisher;
import com.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final UserDeviceRepository userDeviceRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserEventPublisher eventPublisher;
    private final UserMapper userMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already registered", "EMAIL_EXISTS");
        }

        // Check if phone already exists
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessException("Phone number already registered", "PHONE_EXISTS");
        }

        // Create new user
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .address(request.getAddress())
                .preferredLanguage(request.getPreferredLanguage())
                .role(UserRole.USER)
                .status(UserStatus.ACTIVE)
                .emailVerified(false)
                .phoneVerified(false)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully with ID: {}", user.getId());

        // Publish user registered event
        eventPublisher.publishUserRegisteredEvent(user);

        // Generate tokens
        return generateAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.info("Logging in user with email: {}", request.getEmail());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND", 404));

            // Check if user is active
            if (!user.isActive()) {
                throw new BusinessException("User account is not active", "USER_INACTIVE", 403);
            }

            // Update last login
            userRepository.updateLastLogin(user.getId());

            // Register device if provided
            if (request.getDeviceToken() != null && !request.getDeviceToken().isEmpty()) {
                registerDevice(user, request);
            }

            // Update refresh token
            String refreshToken = jwtService.generateRefreshToken(user);
            user.setRefreshToken(refreshToken);
            userRepository.save(user);

            // Publish user logged in event
            eventPublisher.publishUserLoggedInEvent(user);

            log.info("User logged in successfully: {}", user.getEmail());

            return generateAuthResponse(user);

        } catch (Exception e) {
            log.error("Login failed for user {}: {}", request.getEmail(), e.getMessage());
            throw new BusinessException("Invalid credentials", "INVALID_CREDENTIALS", 401);
        }
    }

    @Transactional
    @CacheEvict(value = "users", key = "#userId")
    public void logout(Long userId, String deviceToken) {
        log.info("Logging out user with ID: {}", userId);

        if (deviceToken != null) {
            userDeviceRepository.findByDeviceToken(deviceToken)
                    .ifPresent(device -> {
                        device.setIsActive(false);
                        userDeviceRepository.save(device);
                        log.info("Device deactivated for user: {}", userId);
                    });
        }

        // Clear refresh token
        userRepository.updateRefreshToken(userId, null);

        eventPublisher.publishUserLoggedOutEvent(userId);
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        log.info("Refreshing token");

        if (!jwtService.validateToken(refreshToken)) {
            throw new BusinessException("Invalid or expired refresh token", "INVALID_REFRESH_TOKEN", 401);
        }

        if (!jwtService.isRefreshToken(refreshToken)) {
            throw new BusinessException("Invalid token type", "INVALID_TOKEN_TYPE", 401);
        }

        String email = jwtService.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND", 404));

        // Check if refresh token matches
        if (user.getRefreshToken() == null || !user.getRefreshToken().equals(refreshToken)) {
            throw new BusinessException("Invalid refresh token", "INVALID_REFRESH_TOKEN", 401);
        }

        // Generate new tokens
        String newRefreshToken = jwtService.generateRefreshToken(user);
        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);

        return generateAuthResponse(user);
    }

    private void registerDevice(User user, LoginRequest request) {
        // Deactivate existing devices for this device ID
        if (request.getDeviceId() != null) {
            userDeviceRepository.findByUserId(user.getId()).stream()
                    .filter(d -> request.getDeviceId().equals(d.getDeviceId()))
                    .forEach(d -> d.setIsActive(false));
        }

        UserDevice device = UserDevice.builder()
                .user(user)
                .deviceToken(request.getDeviceToken())
                .deviceType(DeviceType.valueOf(request.getDeviceType()))
                .deviceId(request.getDeviceId())
                .isActive(true)
                .lastUsedAt(LocalDateTime.now())
                .build();

        userDeviceRepository.save(device);
        log.info("Device registered for user: {}", user.getId());
    }

    private AuthResponse generateAuthResponse(User user) {
        String token = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        UserResponse userResponse = userMapper.toUserResponse(user);

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .expiresIn(jwtService.extractExpiration(token).getTime())
                .user(userResponse)
                .build();
    }
}
