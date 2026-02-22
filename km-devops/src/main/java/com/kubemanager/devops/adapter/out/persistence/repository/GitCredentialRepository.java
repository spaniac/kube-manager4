package com.kubemanager.devops.adapter.out.persistence.repository;

import com.kubemanager.devops.adapter.out.persistence.entity.GitCredentialEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitCredentialRepository extends JpaRepository<GitCredentialEntity, Long> {

    Page<GitCredentialEntity> findByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId, Pageable pageable);

    boolean existsByNameAndWorkspaceId(String name, Long workspaceId);
}
