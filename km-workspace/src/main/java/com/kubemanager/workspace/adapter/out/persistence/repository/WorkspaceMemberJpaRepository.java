package com.kubemanager.workspace.adapter.out.persistence.repository;

import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceMemberEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkspaceMemberJpaRepository extends JpaRepository<WorkspaceMemberEntity, Long> {

    Optional<WorkspaceMemberEntity> findByWorkspaceIdAndUserId(Long workspaceId, Long userId);

    List<WorkspaceMemberEntity> findByWorkspaceId(Long workspaceId);

    @Modifying
    @Query("DELETE FROM WorkspaceMemberEntity m WHERE m.workspaceId = :workspaceId AND m.userId = :userId")
    void deleteByWorkspaceIdAndUserId(@Param("workspaceId") Long workspaceId, @Param("userId") Long userId);
}
