package com.kubemanager.edge.domain.model;

import java.time.Instant;
import java.util.Map;

public record EdgeNode(
        String name,
        String uid,
        EdgeNodeStatus status,
        String edgeCoreVersion,
        String kubeletVersion,
        EdgeNodeSpec spec,
        NodeResources allocatable,
        NodeResources capacity,
        Instant lastHeartbeat,
        Map<String, String> labels,
        EdgeNodeMetadata metadata
) {}
