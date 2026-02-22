package com.kubemanager.monitor.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.domain.model.AlertRule;
import com.kubemanager.monitor.domain.model.AlertSeverity;

import java.util.Map;

public interface ManageAlertRuleUseCase {

    record CreateAlertRuleCommand(
            String name,
            String description,
            Long clusterId,
            String promqlExpr,
            AlertSeverity severity,
            String duration,
            Long channelId,
            Map<String, String> labels,
            Map<String, String> annotations,
            Long createdBy
    ) {}

    record UpdateAlertRuleCommand(
            Long id,
            String name,
            String description,
            String promqlExpr,
            AlertSeverity severity,
            String duration,
            Long channelId,
            Map<String, String> labels,
            Map<String, String> annotations,
            boolean enabled
    ) {}

    AlertRule create(CreateAlertRuleCommand command);

    AlertRule getById(Long id);

    PageResponse<AlertRule> list(PageRequest pageRequest, Long clusterId);

    AlertRule update(UpdateAlertRuleCommand command);

    void delete(Long id);
}
