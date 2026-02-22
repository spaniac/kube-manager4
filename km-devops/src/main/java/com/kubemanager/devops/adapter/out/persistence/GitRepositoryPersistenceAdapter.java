package com.kubemanager.devops.adapter.out.persistence;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.out.persistence.mapper.GitPersistenceMapper;
import com.kubemanager.devops.adapter.out.persistence.repository.GitRepositoryRepository;
import com.kubemanager.devops.application.port.out.GitRepositoryPersistencePort;
import com.kubemanager.devops.domain.model.GitRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GitRepositoryPersistenceAdapter implements GitRepositoryPersistencePort {

    private final GitRepositoryRepository gitRepositoryRepository;
    private final GitPersistenceMapper mapper;

    @Override
    public GitRepository save(GitRepository gitRepository) {
        var entity = mapper.toEntity(gitRepository);
        var saved = gitRepositoryRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<GitRepository> findById(Long id) {
        return gitRepositoryRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<GitRepository> findAll(Pageable pageable, Long workspaceId) {
        var page = workspaceId != null
                ? gitRepositoryRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId, pageable)
                : gitRepositoryRepository.findAll(pageable);
        return PageResponse.from(page.map(mapper::toDomain));
    }

    @Override
    public boolean existsByNameAndWorkspaceId(String name, Long workspaceId) {
        return gitRepositoryRepository.existsByNameAndWorkspaceId(name, workspaceId);
    }

    @Override
    public void deleteById(Long id) {
        gitRepositoryRepository.deleteById(id);
    }
}
