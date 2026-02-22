package com.kubemanager.logging.adapter.in.rest.dto;

public record PodLogRequest(
        String container,
        Integer tailLines,
        Integer sinceSeconds
) {}
