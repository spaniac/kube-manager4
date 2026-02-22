package com.kubemanager.workspace.adapter.out.persistence.repository;

import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceQuotaEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceQuotaJpaRepository extends JpaRepository<WorkspaceQuotaEntity, Long> {

    Optional<WorkspaceQuotaEntity> findByWorkspaceId(Long workspaceId);
}
