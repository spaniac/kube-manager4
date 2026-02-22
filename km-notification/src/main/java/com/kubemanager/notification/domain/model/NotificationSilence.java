package com.kubemanager.notification.domain.model;

import java.time.Instant;

public record NotificationSilence(
        Long id,
        Long userId,
        String eventPattern,
        String reason,
        Instant startsAt,
        Instant endsAt,
        Instant createdAt
) {}
