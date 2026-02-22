package com.kubemanager.monitor.application.port.in;

import com.kubemanager.monitor.domain.model.MetricPreset;

import java.util.List;

public interface GetMetricPresetsUseCase {

    List<MetricPreset> getPresets(String category);

    List<MetricPreset> getAllPresets();
}
