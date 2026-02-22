package com.kubemanager.monitor.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.domain.model.Dashboard;
import com.kubemanager.monitor.domain.model.DashboardPanel;

import java.util.List;

public interface ManageDashboardUseCase {

    record CreateDashboardCommand(
            String name,
            String description,
            Long clusterId,
            boolean isDefault,
            List<DashboardPanel> panels,
            Long createdBy
    ) {}

    record UpdateDashboardCommand(
            Long id,
            String name,
            String description,
            boolean isDefault,
            List<DashboardPanel> panels
    ) {}

    Dashboard create(CreateDashboardCommand command);

    Dashboard getById(Long id);

    PageResponse<Dashboard> list(PageRequest pageRequest, Long clusterId);

    Dashboard update(UpdateDashboardCommand command);

    void delete(Long id);
}
