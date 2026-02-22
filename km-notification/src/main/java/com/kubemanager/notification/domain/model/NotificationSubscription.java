package com.kubemanager.notification.domain.model;

import java.time.Instant;

public record NotificationSubscription(
        Long id,
        Long userId,
        String eventPattern,
        Long channelId,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {}
