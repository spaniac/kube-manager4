package com.kubemanager.edge.adapter.in.rest.dto;

import java.util.List;

public record DeviceModelResponse(
        String name,
        String namespace,
        String displayName,
        String description,
        List<PropertyDefinitionResponse> properties,
        String protocol
) {
    public record PropertyDefinitionResponse(
            String name,
            String description,
            String type,
            String accessMode
    ) {}
}
