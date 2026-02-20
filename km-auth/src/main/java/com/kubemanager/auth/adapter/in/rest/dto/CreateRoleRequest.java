package com.kubemanager.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateRoleRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull String scope,
        @Size(max = 100) String displayName,
        String description,
        List<PermissionDto> permissions
) {
    public record PermissionDto(String resource, List<String> actions) {}
}
