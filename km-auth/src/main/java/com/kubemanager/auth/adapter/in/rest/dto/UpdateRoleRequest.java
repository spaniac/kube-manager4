package com.kubemanager.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateRoleRequest(
        @Size(max = 100) String displayName,
        String description,
        List<CreateRoleRequest.PermissionDto> permissions
) {}
