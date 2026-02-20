package com.kubemanager.auth.adapter.out.persistence.repository;

import com.kubemanager.auth.adapter.out.persistence.entity.RoleBindingEntity;
import com.kubemanager.auth.domain.model.RoleScope;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoleBindingJpaRepository extends JpaRepository<RoleBindingEntity, Long> {

    List<RoleBindingEntity> findByUserId(Long userId);

    @Query("""
            SELECT rb FROM RoleBindingEntity rb
            WHERE (:userId IS NULL OR rb.userId = :userId)
            AND (:scopeType IS NULL OR rb.scopeType = :scopeType)
            AND (:scopeRef IS NULL OR rb.scopeRef = :scopeRef)
            """)
    List<RoleBindingEntity> findWithFilters(
            @Param("userId") Long userId,
            @Param("scopeType") RoleScope scopeType,
            @Param("scopeRef") String scopeRef);
}
