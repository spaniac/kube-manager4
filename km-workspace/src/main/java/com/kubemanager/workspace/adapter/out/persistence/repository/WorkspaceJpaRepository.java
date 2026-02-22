package com.kubemanager.workspace.adapter.out.persistence.repository;

import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface WorkspaceJpaRepository extends JpaRepository<WorkspaceEntity, Long> {

    @Query("SELECT w FROM WorkspaceEntity w WHERE w.id = :id AND w.deletedAt IS NULL")
    Optional<WorkspaceEntity> findActiveById(@Param("id") Long id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Query("SELECT w FROM WorkspaceEntity w WHERE w.deletedAt IS NULL ORDER BY w.createdAt DESC")
    Page<WorkspaceEntity> findAllActive(Pageable pageable);

    @Modifying
    @Query("UPDATE WorkspaceEntity w SET w.deletedAt = :now WHERE w.id = :id")
    void softDelete(@Param("id") Long id, @Param("now") Instant now);
}
