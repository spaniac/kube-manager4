package com.kubemanager.notification.adapter.in.rest.dto;

import java.time.Instant;

public record SubscriptionResponse(
        Long id,
        Long userId,
        String eventPattern,
        Long channelId,
        boolean enabled,
        Instant createdAt,
        Instant updatedAt
) {}
