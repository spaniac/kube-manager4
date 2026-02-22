package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.common.core.dto.PageResponse;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AppReleasePersistencePort {

    AppRelease save(AppRelease release);

    Optional<AppRelease> findById(Long id);

    Optional<AppRelease> findByReleaseNameAndClusterIdAndNamespace(String releaseName, Long clusterId, String namespace);

    PageResponse<AppRelease> findAll(Pageable pageable, Long clusterId, String namespace);

    boolean existsByReleaseNameAndClusterIdAndNamespace(String releaseName, Long clusterId, String namespace);

    void deleteById(Long id);
}
