package com.kubemanager.notification.domain.model;

import java.time.Instant;

public record InAppNotification(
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
