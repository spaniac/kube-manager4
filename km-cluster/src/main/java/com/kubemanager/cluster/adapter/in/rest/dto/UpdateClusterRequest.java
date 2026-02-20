package com.kubemanager.cluster.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

import java.util.Map;

public record UpdateClusterRequest(
        @Size(max = 200) String displayName,
        String description,
        Map<String, String> labels
) {}
