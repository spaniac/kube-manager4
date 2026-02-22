package com.kubemanager.appstore.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpgradeAppRequest(
        @NotBlank String chartVersion,
        @NotNull Long clusterId,
        @NotBlank String namespace,
        String values
) {}
