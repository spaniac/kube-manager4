package com.kubemanager.auth.domain.model;

import java.time.Instant;
import java.util.List;

public record Role(
        Long id,
        String name,
        RoleScope scope,
        String displayName,
        String description,
        List<Permission> permissions,
        boolean builtIn,
        Instant createdAt,
        Instant updatedAt
) {}
