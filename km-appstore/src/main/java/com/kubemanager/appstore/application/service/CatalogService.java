package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.in.GetAppDetailUseCase;
import com.kubemanager.appstore.application.port.in.SearchCatalogUseCase;
import com.kubemanager.appstore.application.port.out.AppTemplatePersistencePort;
import com.kubemanager.appstore.application.port.out.AppVersionPersistencePort;
import com.kubemanager.appstore.domain.exception.AppstoreErrorCode;
import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CatalogService implements SearchCatalogUseCase, GetAppDetailUseCase {

    private final AppTemplatePersistencePort templatePersistencePort;
    private final AppVersionPersistencePort versionPersistencePort;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppTemplate> search(PageRequest pageRequest, String category, Long repoId) {
        return templatePersistencePort.findAll(
                pageRequest.toSpringPageable(), category, repoId, pageRequest.search());
    }

    @Override
    @Transactional(readOnly = true)
    public AppTemplate getById(Long appId) {
        return templatePersistencePort.findById(appId)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.TEMPLATE_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppVersion> getVersions(Long appId) {
        templatePersistencePort.findById(appId)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.TEMPLATE_NOT_FOUND));
        return versionPersistencePort.findByTemplateId(appId);
    }

    @Override
    @Transactional(readOnly = true)
    public AppVersion getVersion(Long appId, String version) {
        templatePersistencePort.findById(appId)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.TEMPLATE_NOT_FOUND));
        return versionPersistencePort.findByTemplateIdAndChartVersion(appId, version)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.VERSION_NOT_FOUND));
    }
}
