package com.kubemanager.notification.domain.model;

import java.time.Instant;
import java.util.Map;

public record NotificationHistory(
        Long id,
        Long channelId,
        String channelName,
        ChannelType channelType,
        String eventType,
        String eventSource,
        String severity,
        String title,
        String message,
        Map<String, Object> metadata,
        NotificationStatus status,
        String errorMessage,
        int retryCount,
        Instant sentAt,
        Instant createdAt
) {}
