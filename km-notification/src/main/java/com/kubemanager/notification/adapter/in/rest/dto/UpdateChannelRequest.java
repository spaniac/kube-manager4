package com.kubemanager.notification.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

import java.util.Map;

public record UpdateChannelRequest(
        @Size(max = 100) String name,
        Map<String, String> config,
        Boolean enabled
) {}
