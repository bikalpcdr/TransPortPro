package com.notification.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationMessage {
    private String to;
    private String subject;
    private String body;
    private String type; // EMAIL, SMS, PUSH
}
