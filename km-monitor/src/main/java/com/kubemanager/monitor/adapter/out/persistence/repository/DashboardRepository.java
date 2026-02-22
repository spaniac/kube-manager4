package com.kubemanager.monitor.adapter.out.persistence.repository;

import com.kubemanager.monitor.adapter.out.persistence.entity.DashboardEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface DashboardRepository extends JpaRepository<DashboardEntity, Long> {

    @Query("SELECT d FROM DashboardEntity d WHERE d.id = :id AND d.deletedAt IS NULL")
    Optional<DashboardEntity> findActiveById(@Param("id") Long id);

    @Query("SELECT d FROM DashboardEntity d WHERE d.deletedAt IS NULL ORDER BY d.createdAt DESC")
    Page<DashboardEntity> findAllActive(Pageable pageable);

    @Query("SELECT d FROM DashboardEntity d WHERE d.clusterId = :clusterId AND d.deletedAt IS NULL ORDER BY d.createdAt DESC")
    Page<DashboardEntity> findAllActiveByClusterId(@Param("clusterId") Long clusterId, Pageable pageable);

    boolean existsByNameAndClusterIdAndDeletedAtIsNull(String name, Long clusterId);

    @Modifying
    @Query("UPDATE DashboardEntity d SET d.deletedAt = :now WHERE d.id = :id")
    void softDelete(@Param("id") Long id, @Param("now") Instant now);
}
