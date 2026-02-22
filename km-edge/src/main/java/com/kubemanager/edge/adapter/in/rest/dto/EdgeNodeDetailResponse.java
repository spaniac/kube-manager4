package com.kubemanager.edge.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record EdgeNodeDetailResponse(
        String name,
        String uid,
        String status,
        String edgeCoreVersion,
        String kubeletVersion,
        String architecture,
        String os,
        String region,
        String location,
        ResourcesResponse allocatable,
        ResourcesResponse capacity,
        Instant lastHeartbeat,
        Map<String, String> labels
) {
    public record ResourcesResponse(String cpu, String memory, String pods) {}
}
