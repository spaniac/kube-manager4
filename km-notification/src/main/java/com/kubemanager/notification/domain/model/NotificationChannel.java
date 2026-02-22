package com.kubemanager.notification.domain.model;

import java.time.Instant;
import java.util.Map;

public record NotificationChannel(
        Long id,
        String name,
        ChannelType type,
        Map<String, String> config,
        boolean enabled,
        boolean verified,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
