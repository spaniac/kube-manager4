package com.kubemanager.devops.adapter.out.persistence;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.out.persistence.mapper.GitPersistenceMapper;
import com.kubemanager.devops.adapter.out.persistence.repository.ArgoCDApplicationRepository;
import com.kubemanager.devops.application.port.out.ArgoCDApplicationPersistencePort;
import com.kubemanager.devops.domain.model.ArgoCDApplication;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ArgoCDApplicationPersistenceAdapter implements ArgoCDApplicationPersistencePort {

    private final ArgoCDApplicationRepository repository;
    private final GitPersistenceMapper mapper;

    @Override
    public ArgoCDApplication save(ArgoCDApplication application) {
        var entity = mapper.toEntity(application);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ArgoCDApplication> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ArgoCDApplication> findByArgocdName(String argocdName) {
        return repository.findByArgocdName(argocdName)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<ArgoCDApplication> findAll(Pageable pageable, Long workspaceId) {
        var page = workspaceId != null
                ? repository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId, pageable)
                : repository.findAll(pageable);
        return PageResponse.from(page.map(mapper::toDomain));
    }
}
