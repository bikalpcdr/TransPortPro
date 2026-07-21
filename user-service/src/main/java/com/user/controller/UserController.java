package com.user.controller;

import com.transport.shared.annotation.SuccessMessage;
import com.transport.shared.dto.request.UpdateProfileRequest;
import com.transport.shared.dto.response.UserResponse;
import com.transport.shared.enums.UserRole;
import com.transport.shared.enums.UserStatus;
import com.user.service.UserService;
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

import static com.transport.shared.constant.MessageConstant.*;

/**
 * @author bikalpa.chaudharii
 * @project TransPortPro
 * @created 26/7/21
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    @SuccessMessage(entity = USER, action = FETCHED)
    public UserResponse getUserById(@PathVariable Long id) {
        log.info("GET /api/users/{}", id);
        return userService.getUserById(id);
    }

    @GetMapping("/email/{email}")
    @SuccessMessage(entity = USER, action = FETCHED)
    public UserResponse getUserByEmail(@PathVariable String email) {
        log.info("GET /api/users/email/{}", email);
        return userService.getUserByEmail(email);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = USER, action = FETCHED)
    public Page<UserResponse> getAllUsers(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.info("GET /api/users with pagination");
        return userService.getAllUsers(pageable);
    }

    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = USER, action = FETCHED)
    public List<UserResponse> getUsersByRole(@PathVariable UserRole role) {
        log.info("GET /api/users/role/{}", role);
        return userService.getUsersByRole(role);
    }

    @GetMapping("/active")
    @SuccessMessage(entity = USER, action = FETCHED)
    public List<UserResponse> getActiveUsers() {
        log.info("GET /api/users/active");
        return userService.getActiveUsers();
    }

    @PutMapping("/{id}")
    @SuccessMessage(entity = USER, action = UPDATED)
    public UserResponse updateProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request) {
        log.info("PUT /api/users/{}", id);
        return userService.updateProfile(id, request);
    }

    @PostMapping("/{id}/change-password")
    @SuccessMessage(entity = PASSWORD, action = UPDATED)
    public void changePassword(
            @PathVariable Long id, @RequestParam String oldPassword, @RequestParam String newPassword) {
        log.info("POST /api/users/{}/change-password", id);
        userService.changePassword(id, oldPassword, newPassword);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = USER, action = UPDATED)
    public void updateUserStatus(@PathVariable Long id, @RequestParam UserStatus status) {
        log.info("PUT /api/users/{}/status to {}", id, status);
        userService.updateUserStatus(id, status);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SuccessMessage(entity = USER, action = DELETED)
    public void deleteUser(@PathVariable Long id) {
        log.info("DELETE /api/users/{}", id);
        userService.deleteUser(id);
    }

    @GetMapping("/stats/count")
    @SuccessMessage(entity = USER_STATS, action = FETCHED)
    public Long getActiveUserCount() {
        log.info("GET /api/users/stats/count");
        return  userService.countActiveUsers();
    }

    @GetMapping("/exists/email")
    @SuccessMessage(entity = USER, action = CHECKED)
    public Boolean checkEmailExists(@RequestParam String email) {
        log.info("GET /api/users/exists/email?email={}", email);
        return userService.existsByEmail(email);
    }

    @GetMapping("/exists/phone")
    @SuccessMessage(entity = USER, action = CHECKED)
    public Boolean checkPhoneExists(@RequestParam String phone) {
        log.info("GET /api/users/exists/phone?phone={}", phone);
        return userService.existsByPhone(phone);
    }
}
