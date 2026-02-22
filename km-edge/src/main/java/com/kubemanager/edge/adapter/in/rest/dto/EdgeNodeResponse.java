package com.kubemanager.edge.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record EdgeNodeResponse(
        String name,
        String uid,
        String status,
        String edgeCoreVersion,
        String kubeletVersion,
        String architecture,
        String os,
        String region,
        String location,
        Instant lastHeartbeat,
        Map<String, String> labels
) {}
