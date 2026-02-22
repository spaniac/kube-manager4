package com.kubemanager.monitor.adapter.out.prometheus;

import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.monitor.application.port.out.PrometheusQueryPort;
import com.kubemanager.monitor.domain.exception.MonitorErrorCode;
import com.kubemanager.monitor.domain.model.MetricQueryResult;
import com.kubemanager.monitor.domain.model.MetricSeries;
import com.kubemanager.monitor.domain.model.MetricValue;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class PrometheusQueryAdapter implements PrometheusQueryPort {

    private final WebClient prometheusWebClient;

    @Override
    public MetricQueryResult queryRange(String query, Instant start, Instant end, String step) {
        try {
            Map<String, Object> response = prometheusWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/query_range")
                            .queryParam("query", query)
                            .queryParam("start", start.getEpochSecond())
                            .queryParam("end", end.getEpochSecond())
                            .queryParam("step", step)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return parsePrometheusResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Prometheus query_range failed: query={}, status={}", query, e.getStatusCode(), e);
            throw new KmException(MonitorErrorCode.PROMETHEUS_QUERY_FAILED);
        } catch (Exception e) {
            log.error("Prometheus query_range error: query={}", query, e);
            throw new KmException(MonitorErrorCode.PROMETHEUS_UNAVAILABLE);
        }
    }

    @Override
    public MetricQueryResult queryInstant(String query) {
        try {
            Map<String, Object> response = prometheusWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/query")
                            .queryParam("query", query)
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return parsePrometheusResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Prometheus query failed: query={}, status={}", query, e.getStatusCode(), e);
            throw new KmException(MonitorErrorCode.PROMETHEUS_QUERY_FAILED);
        } catch (Exception e) {
            log.error("Prometheus query error: query={}", query, e);
            throw new KmException(MonitorErrorCode.PROMETHEUS_UNAVAILABLE);
        }
    }

    @Override
    public List<Map<String, Object>> getAlerts() {
        try {
            Map<String, Object> response = prometheusWebClient.get()
                    .uri("/api/v1/alerts")
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response == null || response.get("data") == null) {
                return Collections.emptyList();
            }

            Map<String, Object> data = (Map<String, Object>) response.get("data");
            Object alerts = data.get("alerts");
            if (alerts instanceof List<?> alertList) {
                return (List<Map<String, Object>>) alertList;
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Prometheus alerts query error", e);
            throw new KmException(MonitorErrorCode.PROMETHEUS_UNAVAILABLE);
        }
    }

    @SuppressWarnings("unchecked")
    private MetricQueryResult parsePrometheusResponse(Map<String, Object> response) {
        if (response == null || !"success".equals(response.get("status"))) {
            return new MetricQueryResult("vector", Collections.emptyList());
        }

        Map<String, Object> data = (Map<String, Object>) response.get("data");
        if (data == null) {
            return new MetricQueryResult("vector", Collections.emptyList());
        }

        String resultType = (String) data.getOrDefault("resultType", "vector");
        List<Map<String, Object>> resultList = (List<Map<String, Object>>) data.getOrDefault("result", Collections.emptyList());

        List<MetricSeries> series = resultList.stream()
                .map(this::parseMetricSeries)
                .toList();

        return new MetricQueryResult(resultType, series);
    }

    @SuppressWarnings("unchecked")
    private MetricSeries parseMetricSeries(Map<String, Object> raw) {
        Map<String, String> metric = (Map<String, String>) raw.getOrDefault("metric", Collections.emptyMap());

        List<MetricValue> values;
        if (raw.containsKey("values")) {
            List<List<Object>> rawValues = (List<List<Object>>) raw.get("values");
            values = rawValues.stream()
                    .map(v -> new MetricValue(
                            ((Number) v.get(0)).doubleValue(),
                            String.valueOf(v.get(1))
                    ))
                    .toList();
        } else if (raw.containsKey("value")) {
            List<Object> rawValue = (List<Object>) raw.get("value");
            values = List.of(new MetricValue(
                    ((Number) rawValue.get(0)).doubleValue(),
                    String.valueOf(rawValue.get(1))
            ));
        } else {
            values = Collections.emptyList();
        }

        return new MetricSeries(metric, values);
    }
}
