package com.kubemanager.monitor.adapter.out.persistence.repository;

import com.kubemanager.monitor.adapter.out.persistence.entity.AlertRuleEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlertRuleRepository extends JpaRepository<AlertRuleEntity, Long> {

    @Query("SELECT a FROM AlertRuleEntity a ORDER BY a.createdAt DESC")
    Page<AlertRuleEntity> findAllOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT a FROM AlertRuleEntity a WHERE a.clusterId = :clusterId ORDER BY a.createdAt DESC")
    Page<AlertRuleEntity> findByClusterId(@Param("clusterId") Long clusterId, Pageable pageable);
}
