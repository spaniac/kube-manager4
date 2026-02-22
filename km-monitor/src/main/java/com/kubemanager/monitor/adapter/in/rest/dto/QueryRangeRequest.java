package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record QueryRangeRequest(
        @NotNull Long clusterId,
        @NotBlank String query,
        @NotNull Instant start,
        @NotNull Instant end,
        @NotBlank String step
) {}
