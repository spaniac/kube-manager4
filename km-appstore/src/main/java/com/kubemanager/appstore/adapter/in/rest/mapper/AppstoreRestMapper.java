package com.kubemanager.appstore.adapter.in.rest.mapper;

import com.kubemanager.appstore.adapter.in.rest.dto.AppCategoryResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.AppReleaseResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.AppTemplateResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.AppVersionResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.ChartRepoResponse;
import com.kubemanager.appstore.domain.model.AppCategory;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;
import com.kubemanager.appstore.domain.model.ChartRepository;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AppstoreRestMapper {

    default AppTemplateResponse toResponse(AppTemplate template) {
        if (template == null) return null;
        return new AppTemplateResponse(
                template.id(),
                template.chartRepoId(),
                template.chartName(),
                template.displayName(),
                template.description(),
                template.iconUrl(),
                template.category(),
                template.homeUrl(),
                template.sourceUrls(),
                template.keywords(),
                template.isFeatured(),
                template.createdAt(),
                template.updatedAt()
        );
    }

    default AppVersionResponse toResponse(AppVersion version) {
        if (version == null) return null;
        return new AppVersionResponse(
                version.id(),
                version.templateId(),
                version.chartVersion(),
                version.appVersion(),
                version.readme(),
                version.valuesYaml(),
                version.valuesSchema(),
                version.chartUrl(),
                version.digest(),
                version.isLatest(),
                version.createdAt()
        );
    }

    default AppReleaseResponse toResponse(AppRelease release) {
        if (release == null) return null;
        return new AppReleaseResponse(
                release.id(),
                release.releaseName(),
                release.chartName(),
                release.chartVersion(),
                release.appVersion(),
                release.clusterId(),
                release.namespace(),
                release.status() != null ? release.status().name() : null,
                release.valuesOverride(),
                release.revision(),
                release.notes(),
                release.installedBy(),
                release.installedAt(),
                release.updatedAt()
        );
    }

    default ChartRepoResponse toResponse(ChartRepository repo) {
        if (repo == null) return null;
        return new ChartRepoResponse(
                repo.id(),
                repo.name(),
                repo.url(),
                repo.repoType() != null ? repo.repoType().name() : null,
                repo.isEnabled(),
                repo.lastSyncedAt(),
                repo.syncStatus() != null ? repo.syncStatus().name() : null,
                repo.createdAt(),
                repo.updatedAt()
        );
    }

    default AppCategoryResponse toResponse(AppCategory category) {
        if (category == null) return null;
        return new AppCategoryResponse(
                category.id(),
                category.name(),
                category.displayName(),
                category.icon(),
                category.description(),
                category.sortOrder()
        );
    }
}
