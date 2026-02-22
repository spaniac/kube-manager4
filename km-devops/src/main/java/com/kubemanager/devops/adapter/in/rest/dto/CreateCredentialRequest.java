package com.kubemanager.devops.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCredentialRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull Long workspaceId,
        @NotBlank String credentialType,
        @NotBlank String data,
        Long createdBy
) {}
