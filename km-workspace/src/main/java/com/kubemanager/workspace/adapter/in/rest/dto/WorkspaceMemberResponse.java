package com.kubemanager.workspace.adapter.in.rest.dto;

import java.time.Instant;

public record WorkspaceMemberResponse(
        Long id,
        Long workspaceId,
        Long userId,
        Long roleId,
        Instant joinedAt
) {}
