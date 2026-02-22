package com.kubemanager.devops.adapter.out.persistence.repository;

import com.kubemanager.devops.adapter.out.persistence.entity.GitRepositoryEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GitRepositoryRepository extends JpaRepository<GitRepositoryEntity, Long> {

    Page<GitRepositoryEntity> findByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId, Pageable pageable);

    boolean existsByNameAndWorkspaceId(String name, Long workspaceId);
}
