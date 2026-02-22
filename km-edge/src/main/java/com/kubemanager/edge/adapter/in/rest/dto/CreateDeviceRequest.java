package com.kubemanager.edge.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CreateDeviceRequest(
        @NotNull Long clusterId,
        @NotBlank String namespace,
        @NotBlank String name,
        @NotBlank String deviceModelRef,
        @NotBlank String edgeNodeName,
        Map<String, String> labels
) {}
