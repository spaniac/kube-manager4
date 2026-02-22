package com.kubemanager.edge.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record OnboardRequest(
        @NotNull Long clusterId,
        String nodeName,
        String region,
        String location,
        Map<String, String> labels
) {}
