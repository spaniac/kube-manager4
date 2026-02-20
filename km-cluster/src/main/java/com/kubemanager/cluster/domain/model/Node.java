package com.kubemanager.cluster.domain.model;

import java.util.List;
import java.util.Map;

public record Node(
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
