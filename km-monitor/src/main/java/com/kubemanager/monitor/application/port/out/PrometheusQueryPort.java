package com.kubemanager.monitor.application.port.out;

import com.kubemanager.monitor.domain.model.MetricQueryResult;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public interface PrometheusQueryPort {

    MetricQueryResult queryRange(String query, Instant start, Instant end, String step);

    MetricQueryResult queryInstant(String query);

    List<Map<String, Object>> getAlerts();
}
