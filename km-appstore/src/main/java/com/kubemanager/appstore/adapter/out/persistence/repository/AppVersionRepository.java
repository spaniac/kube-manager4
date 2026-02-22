package com.kubemanager.appstore.adapter.out.persistence.repository;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppVersionEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppVersionRepository extends JpaRepository<AppVersionEntity, Long> {

    List<AppVersionEntity> findByTemplateIdOrderByCreatedAtDesc(Long templateId);

    Optional<AppVersionEntity> findByTemplateIdAndChartVersion(Long templateId, String chartVersion);

    Optional<AppVersionEntity> findByTemplateIdAndIsLatestTrue(Long templateId);
}
