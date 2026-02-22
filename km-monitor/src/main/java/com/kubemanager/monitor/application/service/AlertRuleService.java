package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.ManageAlertRuleUseCase;
import com.kubemanager.monitor.application.port.out.AlertRulePersistencePort;
import com.kubemanager.monitor.application.port.out.ClusterServicePort;
import com.kubemanager.monitor.application.port.out.MonitorEventPort;
import com.kubemanager.monitor.domain.event.AlertFired;
import com.kubemanager.monitor.domain.exception.MonitorErrorCode;
import com.kubemanager.monitor.domain.model.AlertRule;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class AlertRuleService implements ManageAlertRuleUseCase {

    private final AlertRulePersistencePort persistencePort;
    private final ClusterServicePort clusterServicePort;
    private final MonitorEventPort eventPort;

    @Override
    @Transactional
    public AlertRule create(CreateAlertRuleCommand command) {
        if (!clusterServicePort.clusterExists(command.clusterId())) {
            throw new NotFoundException(MonitorErrorCode.CLUSTER_NOT_FOUND);
        }

        var alertRule = new AlertRule(
                null,
                command.name(),
                command.description(),
                command.clusterId(),
                command.promqlExpr(),
                command.severity(),
                command.duration() != null ? command.duration() : "5m",
                command.channelId(),
                command.labels(),
                command.annotations(),
                true,
                command.createdBy(),
                Instant.now(),
                Instant.now()
        );

        AlertRule saved = persistencePort.save(alertRule);
        log.info("Alert rule created: id={}, name={}, clusterId={}", saved.id(), saved.name(), saved.clusterId());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public AlertRule getById(Long id) {
        return findAlertRule(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlertRule> list(PageRequest pageRequest, Long clusterId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), clusterId);
    }

    @Override
    @Transactional
    public AlertRule update(UpdateAlertRuleCommand command) {
        var existing = findAlertRule(command.id());

        var updated = new AlertRule(
                existing.id(),
                command.name() != null ? command.name() : existing.name(),
                command.description() != null ? command.description() : existing.description(),
                existing.clusterId(),
                command.promqlExpr() != null ? command.promqlExpr() : existing.promqlExpr(),
                command.severity() != null ? command.severity() : existing.severity(),
                command.duration() != null ? command.duration() : existing.duration(),
                command.channelId() != null ? command.channelId() : existing.channelId(),
                command.labels() != null ? command.labels() : existing.labels(),
                command.annotations() != null ? command.annotations() : existing.annotations(),
                command.enabled(),
                existing.createdBy(),
                existing.createdAt(),
                Instant.now()
        );

        AlertRule saved = persistencePort.save(updated);
        log.info("Alert rule updated: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var alertRule = findAlertRule(id);
        persistencePort.deleteById(id);
        log.info("Alert rule deleted: id={}, name={}", alertRule.id(), alertRule.name());
    }

    private AlertRule findAlertRule(Long id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(MonitorErrorCode.ALERT_RULE_NOT_FOUND));
    }
}
