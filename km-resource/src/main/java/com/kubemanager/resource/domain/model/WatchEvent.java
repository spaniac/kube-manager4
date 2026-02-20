package com.kubemanager.resource.domain.model;

public record WatchEvent(
        WatchEventType type,
        K8sResource resource,
        String resourceVersion
) {}
