package com.kubemanager.auth.domain.model;

import java.time.Instant;

public record RoleBinding(
        Long id,
        Long userId,
        Long roleId,
        RoleScope scopeType,
        String scopeRef,
        Instant createdAt
) {}
