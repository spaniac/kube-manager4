package com.kubemanager.monitor.domain.model;

import java.util.List;

public record MetricQueryResult(
        String resultType,
        List<MetricSeries> result
) {}
