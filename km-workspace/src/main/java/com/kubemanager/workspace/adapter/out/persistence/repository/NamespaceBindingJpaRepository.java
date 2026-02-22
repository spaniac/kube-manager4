package com.kubemanager.workspace.adapter.out.persistence.repository;

import com.kubemanager.workspace.adapter.out.persistence.entity.NamespaceBindingEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NamespaceBindingJpaRepository extends JpaRepository<NamespaceBindingEntity, Long> {

    boolean existsByClusterIdAndNamespace(Long clusterId, String namespace);

    List<NamespaceBindingEntity> findByWorkspaceId(Long workspaceId);
}
