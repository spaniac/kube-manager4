package com.kubemanager.monitor.application.port.out;

import com.kubemanager.monitor.domain.model.MetricPreset;

import java.util.List;

public interface MetricPresetPersistencePort {

    List<MetricPreset> findByCategory(String category);

    List<MetricPreset> findAll();
}
