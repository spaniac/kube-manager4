package com.kubemanager.workspace.domain.model;

import java.time.Instant;

public record WorkspaceMember(
        Long id,
        Long workspaceId,
        Long userId,
        Long roleId,
        Instant joinedAt
) {}
