package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.GitCredential;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface GitCredentialPersistencePort {

    GitCredential save(GitCredential credential);

    Optional<GitCredential> findById(Long id);

    PageResponse<GitCredential> findAll(Pageable pageable, Long workspaceId);

    boolean existsByNameAndWorkspaceId(String name, Long workspaceId);

    void deleteById(Long id);
}
