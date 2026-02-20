package com.kubemanager.auth.adapter.in.rest.dto;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        String displayName,
        String avatarUrl,
        String status,
        Instant lastLoginAt,
        Instant createdAt,
        Instant updatedAt
) {}
