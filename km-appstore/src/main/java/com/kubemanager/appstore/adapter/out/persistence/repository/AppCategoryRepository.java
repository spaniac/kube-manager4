package com.kubemanager.appstore.adapter.out.persistence.repository;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppCategoryEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppCategoryRepository extends JpaRepository<AppCategoryEntity, Long> {

    List<AppCategoryEntity> findAllByOrderBySortOrderAsc();
}
