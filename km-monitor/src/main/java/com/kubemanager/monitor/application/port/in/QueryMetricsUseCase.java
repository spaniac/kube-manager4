package com.kubemanager.monitor.application.port.in;

import com.kubemanager.monitor.domain.model.MetricQueryResult;

import java.time.Instant;

public interface QueryMetricsUseCase {

    record QueryRangeCommand(
            Long clusterId,
            String query,
            Instant start,
            Instant end,
            String step
    ) {}

    record QueryInstantCommand(
            Long clusterId,
            String query
    ) {}

    MetricQueryResult queryRange(QueryRangeCommand command);

    MetricQueryResult queryInstant(QueryInstantCommand command);
}
