package com.kubemanager.monitor.adapter.out.persistence.repository;

import com.kubemanager.monitor.adapter.out.persistence.entity.AlertHistoryEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertHistoryRepository extends JpaRepository<AlertHistoryEntity, Long> {

    List<AlertHistoryEntity> findByRuleIdOrderByCreatedAtDesc(Long ruleId);
}
