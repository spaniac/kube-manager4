package com.kubemanager.auth.adapter.in.rest.dto;

import java.time.Instant;

public record RoleBindingResponse(
        Long id,
        Long userId,
        Long roleId,
        String scopeType,
        String scopeRef,
        Instant createdAt
) {}
