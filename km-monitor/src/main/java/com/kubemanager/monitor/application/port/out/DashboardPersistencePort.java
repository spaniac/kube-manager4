package com.kubemanager.monitor.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.domain.model.Dashboard;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DashboardPersistencePort {

    Dashboard save(Dashboard dashboard);

    Optional<Dashboard> findById(Long id);

    PageResponse<Dashboard> findAll(Pageable pageable, Long clusterId);

    boolean existsByNameAndClusterId(String name, Long clusterId);

    void softDelete(Long id);
}
