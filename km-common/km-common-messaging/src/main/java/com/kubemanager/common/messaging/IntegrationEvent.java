package com.kubemanager.common.messaging;

import java.time.Instant;
import java.util.Map;

public record IntegrationEvent(
    String eventId,
    String eventType,
    String source,
    Instant timestamp,
    Map<String, Object> payload
) {}
