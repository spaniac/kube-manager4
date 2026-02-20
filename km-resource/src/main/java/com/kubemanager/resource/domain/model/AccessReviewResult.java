package com.kubemanager.resource.domain.model;

public record AccessReviewResult(
        boolean allowed,
        String reason
) {}
