package com.kubemanager.notification.adapter.in.rest.dto;

import java.time.Instant;

public record InAppNotificationResponse(
        Long id,
        Long userId,
        String title,
        String message,
        String severity,
        String eventType,
        String link,
        boolean read,
        Instant createdAt
) {}
