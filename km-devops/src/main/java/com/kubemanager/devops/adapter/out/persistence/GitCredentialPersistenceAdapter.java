package com.kubemanager.devops.adapter.out.persistence;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.out.persistence.mapper.GitPersistenceMapper;
import com.kubemanager.devops.adapter.out.persistence.repository.GitCredentialRepository;
import com.kubemanager.devops.application.port.out.GitCredentialPersistencePort;
import com.kubemanager.devops.domain.model.GitCredential;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GitCredentialPersistenceAdapter implements GitCredentialPersistencePort {

    private final GitCredentialRepository gitCredentialRepository;
    private final GitPersistenceMapper mapper;

    @Override
    public GitCredential save(GitCredential credential) {
        var entity = mapper.toEntity(credential);
        var saved = gitCredentialRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<GitCredential> findById(Long id) {
        return gitCredentialRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<GitCredential> findAll(Pageable pageable, Long workspaceId) {
        var page = workspaceId != null
                ? gitCredentialRepository.findByWorkspaceIdOrderByCreatedAtDesc(workspaceId, pageable)
                : gitCredentialRepository.findAll(pageable);
        return PageResponse.from(page.map(mapper::toDomain));
    }

    @Override
    public boolean existsByNameAndWorkspaceId(String name, Long workspaceId) {
        return gitCredentialRepository.existsByNameAndWorkspaceId(name, workspaceId);
    }

    @Override
    public void deleteById(Long id) {
        gitCredentialRepository.deleteById(id);
    }
}
