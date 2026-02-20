package com.kubemanager.resource.adapter.in.rest.dto;

import jakarta.validation.constraints.Min;

public record ScaleRequest(
        @Min(0) int replicas
) {}
