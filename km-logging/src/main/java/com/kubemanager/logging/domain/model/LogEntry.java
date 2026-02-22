package com.kubemanager.logging.domain.model;

import java.time.Instant;
import java.util.Map;

public record LogEntry(
        Instant timestamp,
        String namespace,
        String podName,
        String containerName,
        String message,
        LogLevel level,
        Map<String, String> labels
) {}
