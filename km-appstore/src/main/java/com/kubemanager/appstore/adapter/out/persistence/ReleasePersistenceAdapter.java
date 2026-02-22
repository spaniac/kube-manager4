package com.kubemanager.appstore.adapter.out.persistence;

import com.kubemanager.appstore.adapter.out.persistence.mapper.ReleasePersistenceMapper;
import com.kubemanager.appstore.adapter.out.persistence.repository.AppReleaseRepository;
import com.kubemanager.appstore.application.port.out.AppReleasePersistencePort;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.common.core.dto.PageResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ReleasePersistenceAdapter implements AppReleasePersistencePort {

    private final AppReleaseRepository releaseRepository;
    private final ReleasePersistenceMapper mapper;

    @Override
    public AppRelease save(AppRelease release) {
        var entity = mapper.toEntity(release);
        var saved = releaseRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<AppRelease> findById(Long id) {
        return releaseRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<AppRelease> findByReleaseNameAndClusterIdAndNamespace(
            String releaseName, Long clusterId, String namespace) {
        return releaseRepository.findByReleaseNameAndClusterIdAndNamespace(releaseName, clusterId, namespace)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<AppRelease> findAll(Pageable pageable, Long clusterId, String namespace) {
        var page = releaseRepository.findAllFiltered(clusterId, namespace, pageable)
                .map(mapper::toDomain);
        return PageResponse.from(page);
    }

    @Override
    public boolean existsByReleaseNameAndClusterIdAndNamespace(
            String releaseName, Long clusterId, String namespace) {
        return releaseRepository.existsByReleaseNameAndClusterIdAndNamespace(releaseName, clusterId, namespace);
    }

    @Override
    public void deleteById(Long id) {
        releaseRepository.deleteById(id);
    }
}
