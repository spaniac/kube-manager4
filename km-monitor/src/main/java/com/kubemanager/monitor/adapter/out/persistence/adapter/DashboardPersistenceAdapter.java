package com.kubemanager.monitor.adapter.out.persistence.adapter;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.out.persistence.mapper.DashboardEntityMapper;
import com.kubemanager.monitor.adapter.out.persistence.repository.DashboardRepository;
import com.kubemanager.monitor.application.port.out.DashboardPersistencePort;
import com.kubemanager.monitor.domain.model.Dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DashboardPersistenceAdapter implements DashboardPersistencePort {

    private final DashboardRepository dashboardRepository;
    private final DashboardEntityMapper mapper;

    @Override
    public Dashboard save(Dashboard dashboard) {
        var entity = mapper.toEntity(dashboard);
        var saved = dashboardRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Dashboard> findById(Long id) {
        return dashboardRepository.findActiveById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<Dashboard> findAll(Pageable pageable, Long clusterId) {
        Page<Dashboard> page;
        if (clusterId != null) {
            page = dashboardRepository.findAllActiveByClusterId(clusterId, pageable)
                    .map(mapper::toDomain);
        } else {
            page = dashboardRepository.findAllActive(pageable)
                    .map(mapper::toDomain);
        }
        return PageResponse.from(page);
    }

    @Override
    public boolean existsByNameAndClusterId(String name, Long clusterId) {
        return dashboardRepository.existsByNameAndClusterIdAndDeletedAtIsNull(name, clusterId);
    }

    @Override
    public void softDelete(Long id) {
        dashboardRepository.softDelete(id, Instant.now());
    }
}
