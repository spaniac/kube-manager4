package com.kubemanager.workspace.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

public record UpdateWorkspaceRequest(
        @Size(max = 200) String displayName,
        String description
) {}
