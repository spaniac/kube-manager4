package com.kubemanager.appstore.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateChartRepoRequest(
        @NotBlank String name,
        @NotBlank String url,
        String repoType,
        String credential
) {}
