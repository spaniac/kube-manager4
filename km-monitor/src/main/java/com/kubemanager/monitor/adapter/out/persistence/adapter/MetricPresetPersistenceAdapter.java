package com.kubemanager.monitor.adapter.out.persistence.adapter;

import com.kubemanager.monitor.adapter.out.persistence.mapper.AlertRuleEntityMapper;
import com.kubemanager.monitor.adapter.out.persistence.repository.MetricPresetRepository;
import com.kubemanager.monitor.application.port.out.MetricPresetPersistencePort;
import com.kubemanager.monitor.domain.model.MetricPreset;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class MetricPresetPersistenceAdapter implements MetricPresetPersistencePort {

    private final MetricPresetRepository metricPresetRepository;
    private final AlertRuleEntityMapper mapper;

    @Override
    public List<MetricPreset> findByCategory(String category) {
        return metricPresetRepository.findByCategoryOrderBySortOrderAsc(category).stream()
                .map(mapper::toPresetDomain)
                .toList();
    }

    @Override
    public List<MetricPreset> findAll() {
        return metricPresetRepository.findAllByOrderBySortOrderAsc().stream()
                .map(mapper::toPresetDomain)
                .toList();
    }
}
