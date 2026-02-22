package com.kubemanager.edge.adapter.in.rest.dto;

import java.time.Instant;

public record OnboardResponse(
        String token,
        Instant expiresAt,
        String cloudCoreAddress,
        String installCommand,
        String nodeName
) {}
