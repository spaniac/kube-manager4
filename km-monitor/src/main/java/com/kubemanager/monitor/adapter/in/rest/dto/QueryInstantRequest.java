package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record QueryInstantRequest(
        @NotNull Long clusterId,
        @NotBlank String query
) {}
