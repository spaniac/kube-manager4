package com.kubemanager.monitor.domain.model;

import java.util.List;
import java.util.Map;

public record MetricSeries(
        Map<String, String> metric,
        List<MetricValue> values
) {}
