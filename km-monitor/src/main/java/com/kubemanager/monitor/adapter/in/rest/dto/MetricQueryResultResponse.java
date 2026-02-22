package com.kubemanager.monitor.adapter.in.rest.dto;

import java.util.List;
import java.util.Map;

public record MetricQueryResultResponse(
        String resultType,
        List<SeriesResponse> result
) {
    public record SeriesResponse(
            Map<String, String> metric,
            List<List<Object>> values
    ) {}
}
