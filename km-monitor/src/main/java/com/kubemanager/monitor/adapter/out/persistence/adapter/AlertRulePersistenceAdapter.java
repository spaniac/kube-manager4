package com.kubemanager.monitor.adapter.out.persistence.adapter;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.out.persistence.mapper.AlertRuleEntityMapper;
import com.kubemanager.monitor.adapter.out.persistence.repository.AlertHistoryRepository;
import com.kubemanager.monitor.adapter.out.persistence.repository.AlertRuleRepository;
import com.kubemanager.monitor.application.port.out.AlertHistoryPersistencePort;
import com.kubemanager.monitor.application.port.out.AlertRulePersistencePort;
import com.kubemanager.monitor.domain.model.AlertRule;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AlertRulePersistenceAdapter implements AlertRulePersistencePort, AlertHistoryPersistencePort {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertHistoryRepository alertHistoryRepository;
    private final AlertRuleEntityMapper mapper;

    // AlertRulePersistencePort

    @Override
    public AlertRule save(AlertRule alertRule) {
        var entity = mapper.toEntity(alertRule);
        var saved = alertRuleRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AlertRule> findById(Long id) {
        return alertRuleRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<AlertRule> findAll(Pageable pageable, Long clusterId) {
        Page<AlertRule> page;
        if (clusterId != null) {
            page = alertRuleRepository.findByClusterId(clusterId, pageable)
                    .map(mapper::toDomain);
        } else {
            page = alertRuleRepository.findAllOrderByCreatedAtDesc(pageable)
                    .map(mapper::toDomain);
        }
        return PageResponse.from(page);
    }

    @Override
    public void deleteById(Long id) {
        alertRuleRepository.deleteById(id);
    }

    // AlertHistoryPersistencePort

    @Override
    public AlertHistoryRecord save(AlertHistoryRecord record) {
        var entity = mapper.toHistoryEntity(record);
        var saved = alertHistoryRepository.save(entity);
        return mapper.toHistoryDomain(saved);
    }

    @Override
    public List<AlertHistoryRecord> findByRuleId(Long ruleId) {
        return alertHistoryRepository.findByRuleIdOrderByCreatedAtDesc(ruleId).stream()
                .map(mapper::toHistoryDomain)
                .toList();
    }
}
