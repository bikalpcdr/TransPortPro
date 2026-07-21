package com.notification.controller;

import com.notification.dto.NotificationMessage;
import com.notification.service.EmailService;
import com.transport.shared.annotation.SuccessMessage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final EmailService emailService;

    @PostMapping("/email")
    @SuccessMessage(entity = "Email", action = "sent")
    public void sendEmail(@Valid @RequestBody NotificationMessage message) {
        emailService.sendEmail(message);
    }
}
