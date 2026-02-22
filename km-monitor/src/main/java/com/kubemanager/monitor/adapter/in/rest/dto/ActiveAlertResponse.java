package com.kubemanager.monitor.adapter.in.rest.dto;

import java.util.Map;

public record ActiveAlertResponse(
        String name,
        String state,
        String severity,
        String message,
        Map<String, String> labels,
        String activeAt
) {}
