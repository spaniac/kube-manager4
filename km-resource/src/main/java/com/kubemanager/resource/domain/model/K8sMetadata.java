package com.kubemanager.resource.domain.model;

import java.time.Instant;
import java.util.Map;

public record K8sMetadata(
        String name,
        String namespace,
        String uid,
        String resourceVersion,
        Instant creationTimestamp,
        Map<String, String> labels,
        Map<String, String> annotations
) {}
