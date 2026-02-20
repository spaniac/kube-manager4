package com.kubemanager.cluster.adapter.in.rest.dto;

import com.kubemanager.cluster.domain.model.NodeResources;
import com.kubemanager.cluster.domain.model.NodeStatus;

import java.util.List;
import java.util.Map;

public record NodeResponse(
        String name,
        NodeStatus status,
        List<String> roles,
        String kubeletVersion,
        String osImage,
        String containerRuntime,
        NodeResources allocatable,
        NodeResources capacity,
        Map<String, String> labels
) {}
