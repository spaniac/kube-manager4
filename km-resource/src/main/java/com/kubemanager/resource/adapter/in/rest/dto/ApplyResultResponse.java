package com.kubemanager.resource.adapter.in.rest.dto;

public record ApplyResultResponse(
        String kind,
        String name,
        String namespace,
        String action
) {}
