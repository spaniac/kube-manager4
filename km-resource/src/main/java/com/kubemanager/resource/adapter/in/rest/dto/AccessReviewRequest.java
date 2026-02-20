package com.kubemanager.resource.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record AccessReviewRequest(
        String namespace,
        @NotBlank String resource,
        @NotBlank String verb,
        String group
) {}
