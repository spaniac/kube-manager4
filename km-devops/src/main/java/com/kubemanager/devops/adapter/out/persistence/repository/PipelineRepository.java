package com.kubemanager.devops.adapter.out.persistence.repository;

import com.kubemanager.devops.adapter.out.persistence.entity.PipelineEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PipelineRepository extends JpaRepository<PipelineEntity, Long> {

    @Query("SELECT p FROM PipelineEntity p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<PipelineEntity> findActiveById(@Param("id") Long id);

    @Query("SELECT p FROM PipelineEntity p WHERE p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    Page<PipelineEntity> findAllActive(Pageable pageable);

    @Query("SELECT p FROM PipelineEntity p WHERE p.workspaceId = :workspaceId AND p.deletedAt IS NULL ORDER BY p.createdAt DESC")
    Page<PipelineEntity> findAllActiveByWorkspaceId(@Param("workspaceId") Long workspaceId, Pageable pageable);

    boolean existsByNameAndWorkspaceIdAndDeletedAtIsNull(String name, Long workspaceId);

    @Modifying
    @Query("UPDATE PipelineEntity p SET p.deletedAt = :now WHERE p.id = :id")
    void softDelete(@Param("id") Long id, @Param("now") Instant now);
}
