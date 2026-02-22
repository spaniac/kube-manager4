package com.kubemanager.notification.adapter.in.rest.dto;

import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.NotificationStatus;

import java.time.Instant;

public record NotificationHistoryResponse(
        Long id,
        Long channelId,
        String channelName,
        ChannelType channelType,
        String eventType,
        String eventSource,
        String severity,
        String title,
        String message,
        NotificationStatus status,
        String errorMessage,
        int retryCount,
        Instant sentAt,
        Instant createdAt
) {}
