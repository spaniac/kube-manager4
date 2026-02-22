package com.kubemanager.workspace.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BindNamespaceRequest(
        @NotNull Long clusterId,
        @NotBlank String namespace
) {}
