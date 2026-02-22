package com.kubemanager.logging.adapter.in.rest.dto;

import java.time.Instant;

public record HistogramRequest(
        Instant startTime,
        Instant endTime,
        String interval
) {
    public HistogramRequest {
        if (interval == null || interval.isBlank()) {
            interval = "hour";
        }
    }
}
