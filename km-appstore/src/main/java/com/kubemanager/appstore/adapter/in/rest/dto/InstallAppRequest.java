package com.kubemanager.appstore.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InstallAppRequest(
        @NotBlank String chartName,
        @NotBlank String chartVersion,
        @NotBlank String releaseName,
        @NotNull Long clusterId,
        @NotBlank String namespace,
        String values
) {}
