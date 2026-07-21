package com.user.controller;

import com.transport.shared.annotation.SuccessMessage;
import com.transport.shared.dto.request.LoginRequest;
import com.transport.shared.dto.request.RegisterRequest;
import com.transport.shared.dto.response.AuthResponse;
import com.user.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import static com.transport.shared.constant.MessageConstant.*;


/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @SuccessMessage(entity = USER, action = REGISTER)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        log.info("Register request received for email: {}", request.getEmail());
        return authService.register(request);
    }

    @PostMapping("/login")
    @SuccessMessage(entity = USER, action = LOGIN)

    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request received for email: {}", request.getEmail());
        return authService.login(request);
    }

    @PostMapping("/logout")
    @SuccessMessage(entity = USER, action = LOGOUT)
    public void logout(@RequestHeader("Authorization") String token, @RequestParam(required = false) String deviceToken) {
        log.info("Logout request received");

        /*
        Extract user ID from token
        In real implementation, get from SecurityContext
        */
        Long userId = extractUserIdFromToken(token);
        authService.logout(userId, deviceToken);
    }

    @PostMapping("/refresh")
    @SuccessMessage(entity = USER, action = REFRESH)
    public AuthResponse refreshToken(@RequestParam String refreshToken) {
        log.info("Token refresh request received");
        return authService.refreshToken(refreshToken);
    }

    private Long extractUserIdFromToken(String token) {
        /*
        In real implementation, extract from JWT
        For now, return a dummy ID (this should be properly implemented)
        */
        return 1L;
    }
}
