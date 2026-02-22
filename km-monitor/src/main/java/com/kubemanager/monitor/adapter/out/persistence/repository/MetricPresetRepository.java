package com.kubemanager.monitor.adapter.out.persistence.repository;

import com.kubemanager.monitor.adapter.out.persistence.entity.MetricPresetEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetricPresetRepository extends JpaRepository<MetricPresetEntity, Long> {

    List<MetricPresetEntity> findByCategoryOrderBySortOrderAsc(String category);

    List<MetricPresetEntity> findAllByOrderBySortOrderAsc();
}
