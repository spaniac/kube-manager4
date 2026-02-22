package com.kubemanager.logging.adapter.in.rest.dto;

import java.time.Instant;

public record HistogramBucketResponse(
        Instant timestamp,
        long count
) {}
