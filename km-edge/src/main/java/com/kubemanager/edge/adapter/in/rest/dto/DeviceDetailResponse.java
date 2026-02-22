package com.kubemanager.edge.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record DeviceDetailResponse(
        String name,
        String uid,
        String namespace,
        String deviceModelRef,
        String edgeNodeName,
        String status,
        List<PropertyResponse> properties,
        Map<String, String> labels
) {
    public record PropertyResponse(
            String name,
            String desired,
            String reported,
            Instant reportedAt
    ) {}
}
