package com.kubemanager.workspace.adapter.in.rest.dto;

import com.kubemanager.workspace.domain.model.WorkspaceStatus;

import java.time.Instant;

public record WorkspaceResponse(
        Long id,
        String name,
        String displayName,
        String description,
        Long ownerId,
        WorkspaceStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
