package com.kubemanager.cluster.adapter.in.rest.dto;

import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record RegisterClusterRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 200) String displayName,
        String description,
        ClusterType type,
        ClusterConnectionType connectionType,
        @NotBlank String kubeconfig,
        Map<String, String> labels
) {}
