package com.kubemanager.devops.adapter.out.persistence.repository;

import com.kubemanager.devops.adapter.out.persistence.entity.ArgoCDApplicationEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArgoCDApplicationRepository extends JpaRepository<ArgoCDApplicationEntity, Long> {

    Page<ArgoCDApplicationEntity> findByWorkspaceIdOrderByCreatedAtDesc(Long workspaceId, Pageable pageable);

    Optional<ArgoCDApplicationEntity> findByArgocdName(String argocdName);
}
