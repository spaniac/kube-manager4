package com.kubemanager.auth.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;

public record RoleResponse(
        Long id,
        String name,
        String scope,
        String displayName,
        String description,
        List<CreateRoleRequest.PermissionDto> permissions,
        boolean builtIn,
        Instant createdAt,
        Instant updatedAt
) {}
