package com.kubemanager.devops.domain.model;

import java.time.Instant;

public record StepStatus(
        String name,
        String status,
        Instant startedAt,
        Instant completedAt
) {}
