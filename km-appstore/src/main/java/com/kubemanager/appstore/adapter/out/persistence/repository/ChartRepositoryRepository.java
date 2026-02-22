package com.kubemanager.appstore.adapter.out.persistence.repository;

import com.kubemanager.appstore.adapter.out.persistence.entity.ChartRepositoryEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChartRepositoryRepository extends JpaRepository<ChartRepositoryEntity, Long> {

    boolean existsByName(String name);
}
