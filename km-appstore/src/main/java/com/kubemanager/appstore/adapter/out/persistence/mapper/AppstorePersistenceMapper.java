package com.kubemanager.appstore.adapter.out.persistence.mapper;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppCategoryEntity;
import com.kubemanager.appstore.adapter.out.persistence.entity.AppTemplateEntity;
import com.kubemanager.appstore.adapter.out.persistence.entity.AppVersionEntity;
import com.kubemanager.appstore.adapter.out.persistence.entity.ChartRepositoryEntity;
import com.kubemanager.appstore.domain.model.AppCategory;
import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;
import com.kubemanager.appstore.domain.model.ChartRepository;
import com.kubemanager.appstore.domain.model.RepoType;
import com.kubemanager.appstore.domain.model.SyncStatus;

import org.mapstruct.Mapper;

import java.util.Collections;

@Mapper(componentModel = "spring")
public interface AppstorePersistenceMapper {

    default AppTemplate toDomain(AppTemplateEntity entity) {
        if (entity == null) return null;
        return new AppTemplate(
                entity.getId(),
                entity.getChartRepoId(),
                entity.getChartName(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getIconUrl(),
                entity.getCategory(),
                entity.getHomeUrl(),
                entity.getSourceUrls() != null ? entity.getSourceUrls() : Collections.emptyList(),
                entity.getKeywords() != null ? entity.getKeywords() : Collections.emptyList(),
                entity.isFeatured(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default AppTemplateEntity toEntity(AppTemplate domain) {
        if (domain == null) return null;
        return AppTemplateEntity.builder()
                .id(domain.id())
                .chartRepoId(domain.chartRepoId())
                .chartName(domain.chartName())
                .displayName(domain.displayName())
                .description(domain.description())
                .iconUrl(domain.iconUrl())
                .category(domain.category())
                .homeUrl(domain.homeUrl())
                .sourceUrls(domain.sourceUrls() != null ? domain.sourceUrls() : Collections.emptyList())
                .keywords(domain.keywords() != null ? domain.keywords() : Collections.emptyList())
                .isFeatured(domain.isFeatured())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default AppVersion toDomain(AppVersionEntity entity) {
        if (entity == null) return null;
        return new AppVersion(
                entity.getId(),
                entity.getTemplateId(),
                entity.getChartVersion(),
                entity.getAppVersion(),
                entity.getReadme(),
                entity.getValuesYaml(),
                entity.getValuesSchema(),
                entity.getChartUrl(),
                entity.getDigest(),
                entity.isLatest(),
                entity.getCreatedAt()
        );
    }

    default AppVersionEntity toEntity(AppVersion domain) {
        if (domain == null) return null;
        return AppVersionEntity.builder()
                .id(domain.id())
                .templateId(domain.templateId())
                .chartVersion(domain.chartVersion())
                .appVersion(domain.appVersion())
                .readme(domain.readme())
                .valuesYaml(domain.valuesYaml())
                .valuesSchema(domain.valuesSchema())
                .chartUrl(domain.chartUrl())
                .digest(domain.digest())
                .isLatest(domain.isLatest())
                .createdAt(domain.createdAt())
                .build();
    }

    default ChartRepository toDomain(ChartRepositoryEntity entity) {
        if (entity == null) return null;
        return new ChartRepository(
                entity.getId(),
                entity.getName(),
                entity.getUrl(),
                RepoType.valueOf(entity.getRepoType()),
                entity.getCredentialEncrypted(),
                entity.isEnabled(),
                entity.getLastSyncedAt(),
                SyncStatus.valueOf(entity.getSyncStatus()),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default ChartRepositoryEntity toEntity(ChartRepository domain) {
        if (domain == null) return null;
        return ChartRepositoryEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .url(domain.url())
                .repoType(domain.repoType() != null ? domain.repoType().name() : "HELM")
                .credentialEncrypted(domain.credentialEncrypted())
                .isEnabled(domain.isEnabled())
                .lastSyncedAt(domain.lastSyncedAt())
                .syncStatus(domain.syncStatus() != null ? domain.syncStatus().name() : "PENDING")
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default AppCategory toDomain(AppCategoryEntity entity) {
        if (entity == null) return null;
        return new AppCategory(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getIcon(),
                entity.getDescription(),
                entity.getSortOrder()
        );
    }
}
