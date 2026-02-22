package com.kubemanager.notification.adapter.in.rest.dto;

import com.kubemanager.notification.domain.model.ChannelType;

import java.time.Instant;

public record ChannelResponse(
        Long id,
        String name,
        ChannelType channelType,
        boolean isEnabled,
        boolean isVerified,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
