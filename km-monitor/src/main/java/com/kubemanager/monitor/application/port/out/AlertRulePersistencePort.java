package com.kubemanager.monitor.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.domain.model.AlertRule;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AlertRulePersistencePort {

    AlertRule save(AlertRule alertRule);

    Optional<AlertRule> findById(Long id);

    PageResponse<AlertRule> findAll(Pageable pageable, Long clusterId);

    void deleteById(Long id);
}
