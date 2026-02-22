package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.GitRepository;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface GitRepositoryPersistencePort {

    GitRepository save(GitRepository gitRepository);

    Optional<GitRepository> findById(Long id);

    PageResponse<GitRepository> findAll(Pageable pageable, Long workspaceId);

    boolean existsByNameAndWorkspaceId(String name, Long workspaceId);

    void deleteById(Long id);
}
