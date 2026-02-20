package com.kubemanager.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

public record CreateRoleBindingRequest(
        @NotNull Long userId,
        @NotNull Long roleId,
        @NotNull String scopeType,
        String scopeRef
) {}
