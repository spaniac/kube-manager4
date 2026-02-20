package com.kubemanager.resource.domain.model;

import java.util.Map;

public record K8sResource(
        String apiVersion,
        String kind,
        K8sMetadata metadata,
        Map<String, Object> spec,
        Map<String, Object> status,
        Map<String, Object> raw
) {}
