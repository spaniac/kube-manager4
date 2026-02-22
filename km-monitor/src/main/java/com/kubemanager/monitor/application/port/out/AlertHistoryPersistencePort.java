package com.kubemanager.monitor.application.port.out;

import com.kubemanager.monitor.domain.model.AlertSeverity;

import java.time.Instant;
import java.util.List;

public interface AlertHistoryPersistencePort {

    record AlertHistoryRecord(
            Long id,
            Long ruleId,
            String ruleName,
            Long clusterId,
            AlertSeverity severity,
            String status,
            String message,
            Instant firedAt,
            Instant resolvedAt,
            Instant createdAt
    ) {}

    AlertHistoryRecord save(AlertHistoryRecord record);

    List<AlertHistoryRecord> findByRuleId(Long ruleId);
}
