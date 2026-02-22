package com.kubemanager.devops.adapter.out.persistence.mapper;

import com.kubemanager.devops.adapter.out.persistence.entity.PipelineEntity;
import com.kubemanager.devops.adapter.out.persistence.entity.PipelineRunEntity;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineRun;
import com.kubemanager.devops.domain.model.PipelineSource;
import com.kubemanager.devops.domain.model.PipelineStatus;
import com.kubemanager.devops.domain.model.PipelineType;
import com.kubemanager.devops.domain.model.TriggerType;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DevopsPersistenceMapper {

    default Pipeline toDomain(PipelineEntity entity) {
        if (entity == null) return null;
        var source = new PipelineSource(
                entity.getGitRepoId(),
                entity.getGitBranch(),
                entity.getPipelineFilePath()
        );
        return new Pipeline(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getWorkspaceId(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.getPipelineType() != null ? PipelineType.valueOf(entity.getPipelineType()) : null,
                source,
                entity.getTriggerType() != null ? TriggerType.valueOf(entity.getTriggerType()) : null,
                entity.getLastRunStatus() != null ? PipelineStatus.valueOf(entity.getLastRunStatus()) : null,
                entity.getLastRunAt(),
                entity.isEnabled(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    default PipelineEntity toEntity(Pipeline domain) {
        if (domain == null) return null;
        return PipelineEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .description(domain.description())
                .workspaceId(domain.workspaceId())
                .clusterId(domain.clusterId())
                .namespace(domain.namespace())
                .pipelineType(domain.pipelineType() != null ? domain.pipelineType().name() : "TEKTON")
                .gitRepoId(domain.source() != null ? domain.source().gitRepoId() : null)
                .gitBranch(domain.source() != null ? domain.source().gitBranch() : "main")
                .pipelineFilePath(domain.source() != null ? domain.source().pipelineFilePath() : null)
                .triggerType(domain.triggerType() != null ? domain.triggerType().name() : "MANUAL")
                .lastRunStatus(domain.lastRunStatus() != null ? domain.lastRunStatus().name() : null)
                .lastRunAt(domain.lastRunAt())
                .isEnabled(domain.isEnabled())
                .createdBy(domain.createdBy())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .deletedAt(domain.deletedAt())
                .build();
    }

    default PipelineRun toDomain(PipelineRunEntity entity) {
        if (entity == null) return null;
        return new PipelineRun(
                entity.getId(),
                entity.getPipelineId(),
                entity.getRunName(),
                entity.getStatus() != null ? PipelineStatus.valueOf(entity.getStatus()) : null,
                entity.getTriggerType() != null ? TriggerType.valueOf(entity.getTriggerType()) : null,
                entity.getTriggerInfo(),
                entity.getParams(),
                entity.getStartedAt(),
                entity.getCompletedAt(),
                entity.getDurationSeconds(),
                entity.getCreatedBy()
        );
    }

    default PipelineRunEntity toEntity(PipelineRun domain) {
        if (domain == null) return null;
        return PipelineRunEntity.builder()
                .id(domain.id())
                .pipelineId(domain.pipelineId())
                .runName(domain.runName())
                .status(domain.status() != null ? domain.status().name() : "RUNNING")
                .triggerType(domain.triggerType() != null ? domain.triggerType().name() : "MANUAL")
                .triggerInfo(domain.triggerInfo() != null ? domain.triggerInfo() : java.util.Map.of())
                .params(domain.params() != null ? domain.params() : java.util.Map.of())
                .startedAt(domain.startedAt())
                .completedAt(domain.completedAt())
                .durationSeconds(domain.durationSeconds())
                .createdBy(domain.createdBy())
                .build();
    }
}
