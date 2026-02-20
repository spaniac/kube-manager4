package com.kubemanager.resource.adapter.in.rest.dto;

public record DryRunResultResponse(
        String kind,
        String name,
        String namespace,
        boolean valid,
        String message
) {}
