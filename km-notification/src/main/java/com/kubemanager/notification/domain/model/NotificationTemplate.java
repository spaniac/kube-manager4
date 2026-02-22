package com.kubemanager.notification.domain.model;

import java.time.Instant;

public record NotificationTemplate(
        Long id,
        String name,
        String eventType,
        ChannelType channelType,
        String titleTemplate,
        String bodyTemplate,
        boolean isDefault,
        Instant createdAt,
        Instant updatedAt
) {}
