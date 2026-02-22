package com.kubemanager.devops.adapter.in.rest.dto;

import java.util.Map;

public record WebhookPayload(
        Map<String, Object> data
) {}
