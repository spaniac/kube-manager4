package com.kubemanager.appstore.adapter.out.persistence;

import com.kubemanager.appstore.adapter.out.persistence.mapper.AppstorePersistenceMapper;
import com.kubemanager.appstore.adapter.out.persistence.repository.AppCategoryRepository;
import com.kubemanager.appstore.adapter.out.persistence.repository.AppTemplateRepository;
import com.kubemanager.appstore.adapter.out.persistence.repository.AppVersionRepository;
import com.kubemanager.appstore.application.port.out.AppCategoryPersistencePort;
import com.kubemanager.appstore.application.port.out.AppTemplatePersistencePort;
import com.kubemanager.appstore.application.port.out.AppVersionPersistencePort;
import com.kubemanager.appstore.domain.model.AppCategory;
import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;
import com.kubemanager.common.core.dto.PageResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CatalogPersistenceAdapter implements AppTemplatePersistencePort, AppVersionPersistencePort, AppCategoryPersistencePort {

    private final AppTemplateRepository templateRepository;
    private final AppVersionRepository versionRepository;
    private final AppCategoryRepository categoryRepository;
    private final AppstorePersistenceMapper mapper;

    // --- AppTemplatePersistencePort ---

    @Override
    public AppTemplate save(AppTemplate template) {
        var entity = mapper.toEntity(template);
        var saved = templateRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AppTemplate> findById(Long id) {
        return templateRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public PageResponse<AppTemplate> findAll(Pageable pageable, String category, Long repoId, String search) {
        var page = templateRepository.findAllFiltered(category, repoId, search, pageable)
                .map(mapper::toDomain);
        return PageResponse.from(page);
    }

    @Override
    public boolean existsByChartRepoIdAndChartName(Long chartRepoId, String chartName) {
        return templateRepository.existsByChartRepoIdAndChartName(chartRepoId, chartName);
    }

    // --- AppVersionPersistencePort ---

    @Override
    public AppVersion save(AppVersion version) {
        var entity = mapper.toEntity(version);
        var saved = versionRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AppVersion> findVersionById(Long id) {
        return versionRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<AppVersion> findByTemplateId(Long templateId) {
        return versionRepository.findByTemplateIdOrderByCreatedAtDesc(templateId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<AppVersion> findByTemplateIdAndChartVersion(Long templateId, String chartVersion) {
        return versionRepository.findByTemplateIdAndChartVersion(templateId, chartVersion)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<AppVersion> findLatestByTemplateId(Long templateId) {
        return versionRepository.findByTemplateIdAndIsLatestTrue(templateId)
                .map(mapper::toDomain);
    }

    // --- AppCategoryPersistencePort ---

    @Override
    public List<AppCategory> findAll() {
        return categoryRepository.findAllByOrderBySortOrderAsc()
                .stream().map(mapper::toDomain).toList();
    }
}
