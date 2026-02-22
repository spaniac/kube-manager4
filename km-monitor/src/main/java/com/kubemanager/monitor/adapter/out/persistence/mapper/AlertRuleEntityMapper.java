package com.kubemanager.monitor.adapter.out.persistence.mapper;

import com.kubemanager.monitor.adapter.out.persistence.entity.AlertHistoryEntity;
import com.kubemanager.monitor.adapter.out.persistence.entity.AlertRuleEntity;
import com.kubemanager.monitor.adapter.out.persistence.entity.MetricPresetEntity;
import com.kubemanager.monitor.application.port.out.AlertHistoryPersistencePort;
import com.kubemanager.monitor.domain.model.AlertRule;
import com.kubemanager.monitor.domain.model.MetricPreset;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AlertRuleEntityMapper {

    default AlertRule toDomain(AlertRuleEntity entity) {
        if (entity == null) return null;
        return new AlertRule(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getClusterId(),
                entity.getPromqlExpr(),
                entity.getSeverity(),
                entity.getDuration(),
                entity.getChannelId(),
                entity.getLabels(),
                entity.getAnnotations(),
                entity.isEnabled(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default AlertRuleEntity toEntity(AlertRule domain) {
        if (domain == null) return null;
        return AlertRuleEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .description(domain.description())
                .clusterId(domain.clusterId())
                .promqlExpr(domain.promqlExpr())
                .severity(domain.severity())
                .duration(domain.duration())
                .channelId(domain.channelId())
                .labels(domain.labels() != null ? domain.labels() : java.util.Map.of())
                .annotations(domain.annotations() != null ? domain.annotations() : java.util.Map.of())
                .enabled(domain.enabled())
                .createdBy(domain.createdBy())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default AlertHistoryPersistencePort.AlertHistoryRecord toHistoryDomain(AlertHistoryEntity entity) {
        if (entity == null) return null;
        return new AlertHistoryPersistencePort.AlertHistoryRecord(
                entity.getId(),
                entity.getRuleId(),
                entity.getRuleName(),
                entity.getClusterId(),
                entity.getSeverity(),
                entity.getStatus(),
                entity.getMessage(),
                entity.getFiredAt(),
                entity.getResolvedAt(),
                entity.getCreatedAt()
        );
    }

    default AlertHistoryEntity toHistoryEntity(AlertHistoryPersistencePort.AlertHistoryRecord domain) {
        if (domain == null) return null;
        return AlertHistoryEntity.builder()
                .id(domain.id())
                .ruleId(domain.ruleId())
                .ruleName(domain.ruleName())
                .clusterId(domain.clusterId())
                .severity(domain.severity())
                .status(domain.status())
                .message(domain.message())
                .firedAt(domain.firedAt())
                .resolvedAt(domain.resolvedAt())
                .createdAt(domain.createdAt())
                .build();
    }

    default MetricPreset toPresetDomain(MetricPresetEntity entity) {
        if (entity == null) return null;
        return new MetricPreset(
                entity.getId(),
                entity.getName(),
                entity.getCategory(),
                entity.getDisplayName(),
                entity.getPromqlQuery(),
                entity.getUnit(),
                entity.getDescription(),
                entity.getSortOrder()
        );
    }
}
