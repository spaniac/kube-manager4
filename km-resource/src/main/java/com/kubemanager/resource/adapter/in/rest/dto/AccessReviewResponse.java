package com.kubemanager.resource.adapter.in.rest.dto;

public record AccessReviewResponse(
        boolean allowed,
        String reason
) {}
