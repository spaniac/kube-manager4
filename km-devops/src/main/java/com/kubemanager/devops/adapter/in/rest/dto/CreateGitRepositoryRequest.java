package com.kubemanager.devops.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateGitRepositoryRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 500) String url,
        @NotBlank String provider,
        String defaultBranch,
        Long credentialId,
        @NotNull Long workspaceId
) {}
