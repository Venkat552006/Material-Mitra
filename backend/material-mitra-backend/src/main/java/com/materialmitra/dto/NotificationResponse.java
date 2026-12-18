package com.materialmitra.dto;

import java.time.LocalDateTime;

import com.materialmitra.entity.Notification;

public record NotificationResponse(
        Long id,
        String message,
        String type,
        String link,
        boolean read,
        LocalDateTime createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getMessage(),
                n.getType(),
                n.getLink(),
                n.isRead(),
                n.getCreatedAt());
    }
}
