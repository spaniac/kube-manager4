package com.kubemanager.workspace.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

public record AddMemberRequest(
        @NotNull Long userId,
        @NotNull Long roleId
) {}
