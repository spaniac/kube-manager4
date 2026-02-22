package com.kubemanager.edge.domain.model;

import java.time.Instant;

public record DeviceProperty(
        String name,
        String desired,
        String reported,
        Instant reportedAt
) {}
