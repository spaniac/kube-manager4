package com.kubemanager.logging.application.port.in;

import java.time.Instant;
import java.util.List;

public interface GetLogHistogramUseCase {

    List<HistogramBucket> getHistogram(Instant startTime, Instant endTime, String interval);

    record HistogramBucket(
            Instant timestamp,
            long count
    ) {}
}
