package com.kubemanager.edge.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateDeviceModelRequest(
        @NotNull Long clusterId,
        @NotBlank String namespace,
        @NotBlank String name,
        String displayName,
        String description,
        List<PropertyDefinitionRequest> properties,
        String protocol
) {
    public record PropertyDefinitionRequest(
            String name,
            String description,
            String type,
            String accessMode
    ) {}
}
