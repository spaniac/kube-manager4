package com.kubemanager.edge.adapter.in.rest.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record UpdateDesiredPropertyRequest(
        @NotEmpty Map<String, String> desiredProperties
) {}
