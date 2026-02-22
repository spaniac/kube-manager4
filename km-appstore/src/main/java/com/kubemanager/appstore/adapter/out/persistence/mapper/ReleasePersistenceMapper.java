package com.kubemanager.appstore.adapter.out.persistence.mapper;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppReleaseEntity;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.appstore.domain.model.ReleaseStatus;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReleasePersistenceMapper {

    default AppRelease toDomain(AppReleaseEntity entity) {
        if (entity == null) return null;
        return new AppRelease(
                entity.getId(),
                entity.getReleaseName(),
                entity.getTemplateId(),
                entity.getChartName(),
                entity.getChartVersion(),
                entity.getAppVersion(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.getWorkspaceId(),
                ReleaseStatus.valueOf(entity.getStatus()),
                entity.getValuesOverride(),
                entity.getRevision(),
                entity.getNotes(),
                entity.getInstalledBy(),
                entity.getInstalledAt(),
                entity.getUpdatedAt()
        );
    }

    default AppReleaseEntity toEntity(AppRelease domain) {
        if (domain == null) return null;
        return AppReleaseEntity.builder()
                .id(domain.id())
                .releaseName(domain.releaseName())
                .templateId(domain.templateId())
                .chartName(domain.chartName())
                .chartVersion(domain.chartVersion())
                .appVersion(domain.appVersion())
                .clusterId(domain.clusterId())
                .namespace(domain.namespace())
                .workspaceId(domain.workspaceId())
                .status(domain.status() != null ? domain.status().name() : "PENDING_INSTALL")
                .valuesOverride(domain.valuesOverride() != null ? domain.valuesOverride() : "{}")
                .revision(domain.revision())
                .notes(domain.notes())
                .installedBy(domain.installedBy())
                .installedAt(domain.installedAt())
                .updatedAt(domain.updatedAt())
                .build();
    }
}
