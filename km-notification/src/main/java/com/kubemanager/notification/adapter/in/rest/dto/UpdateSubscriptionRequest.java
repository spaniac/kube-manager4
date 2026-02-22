package com.kubemanager.notification.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

public record UpdateSubscriptionRequest(
        @Size(max = 255) String eventPattern,
        Boolean enabled
) {}
