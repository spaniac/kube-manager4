package com.kubemanager.edge.domain.model;

import java.time.Instant;
import java.util.List;

public record EdgeNodeMetadata(
        Long id,
        String nodeName,
        Long clusterId,
        String region,
        String location,
        String description,
        List<String> tags,
        Instant createdAt,
        Instant updatedAt
) {}
