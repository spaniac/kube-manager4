package com.kubemanager.appstore.adapter.out.persistence.repository;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppReleaseEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppReleaseRepository extends JpaRepository<AppReleaseEntity, Long> {

    Optional<AppReleaseEntity> findByReleaseNameAndClusterIdAndNamespace(
            String releaseName, Long clusterId, String namespace);

    boolean existsByReleaseNameAndClusterIdAndNamespace(
            String releaseName, Long clusterId, String namespace);

    @Query("SELECT r FROM AppReleaseEntity r WHERE " +
           "(:clusterId IS NULL OR r.clusterId = :clusterId) AND " +
           "(:namespace IS NULL OR :namespace = '' OR r.namespace = :namespace)")
    Page<AppReleaseEntity> findAllFiltered(
            @Param("clusterId") Long clusterId,
            @Param("namespace") String namespace,
            Pageable pageable);
}
