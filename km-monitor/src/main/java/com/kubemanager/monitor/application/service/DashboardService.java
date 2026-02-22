package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.ManageDashboardUseCase;
import com.kubemanager.monitor.application.port.out.DashboardPersistencePort;
import com.kubemanager.monitor.domain.exception.MonitorErrorCode;
import com.kubemanager.monitor.domain.model.Dashboard;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardService implements ManageDashboardUseCase {

    private final DashboardPersistencePort persistencePort;

    @Override
    @Transactional
    public Dashboard create(CreateDashboardCommand command) {
        if (persistencePort.existsByNameAndClusterId(command.name(), command.clusterId())) {
            throw new ConflictException(MonitorErrorCode.DASHBOARD_NAME_DUPLICATE);
        }

        var dashboard = new Dashboard(
                null,
                command.name(),
                command.description(),
                command.clusterId(),
                command.isDefault(),
                command.panels(),
                command.createdBy(),
                Instant.now(),
                Instant.now(),
                null
        );

        Dashboard saved = persistencePort.save(dashboard);
        log.info("Dashboard created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Dashboard getById(Long id) {
        return findActiveDashboard(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Dashboard> list(PageRequest pageRequest, Long clusterId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), clusterId);
    }

    @Override
    @Transactional
    public Dashboard update(UpdateDashboardCommand command) {
        var dashboard = findActiveDashboard(command.id());

        var updated = new Dashboard(
                dashboard.id(),
                command.name() != null ? command.name() : dashboard.name(),
                command.description() != null ? command.description() : dashboard.description(),
                dashboard.clusterId(),
                command.isDefault(),
                command.panels() != null ? command.panels() : dashboard.panels(),
                dashboard.createdBy(),
                dashboard.createdAt(),
                Instant.now(),
                dashboard.deletedAt()
        );

        Dashboard saved = persistencePort.save(updated);
        log.info("Dashboard updated: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var dashboard = findActiveDashboard(id);
        persistencePort.softDelete(id);
        log.info("Dashboard deleted: id={}, name={}", dashboard.id(), dashboard.name());
    }

    private Dashboard findActiveDashboard(Long id) {
        return persistencePort.findById(id)
                .filter(d -> !d.isDeleted())
                .orElseThrow(() -> new NotFoundException(MonitorErrorCode.DASHBOARD_NOT_FOUND));
    }
}
