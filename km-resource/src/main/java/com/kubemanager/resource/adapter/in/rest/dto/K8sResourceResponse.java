package com.kubemanager.resource.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record K8sResourceResponse(
        String apiVersion,
        String kind,
        MetadataResponse metadata,
        Map<String, Object> spec,
        Map<String, Object> status,
        Map<String, Object> raw
) {
    public record MetadataResponse(
            String name,
            String namespace,
            String uid,
            String resourceVersion,
            Instant creationTimestamp,
            Map<String, String> labels,
            Map<String, String> annotations
    ) {}
}
