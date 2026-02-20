package com.kubemanager.resource.adapter.in.rest.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record UpdateResourceRequest(
        @NotEmpty Map<String, Object> manifest
) {}
