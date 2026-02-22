package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.common.core.dto.PageResponse;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AppTemplatePersistencePort {

    AppTemplate save(AppTemplate template);

    Optional<AppTemplate> findById(Long id);

    PageResponse<AppTemplate> findAll(Pageable pageable, String category, Long repoId, String search);

    boolean existsByChartRepoIdAndChartName(Long chartRepoId, String chartName);
}
