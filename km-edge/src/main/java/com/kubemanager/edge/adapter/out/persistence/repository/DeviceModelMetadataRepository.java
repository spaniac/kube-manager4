package com.kubemanager.edge.adapter.out.persistence.repository;

import com.kubemanager.edge.adapter.out.persistence.entity.DeviceModelMetadataEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceModelMetadataRepository extends JpaRepository<DeviceModelMetadataEntity, Long> {

    Optional<DeviceModelMetadataEntity> findByClusterIdAndNamespaceAndModelName(
            Long clusterId, String namespace, String modelName);

    List<DeviceModelMetadataEntity> findByClusterIdAndNamespace(Long clusterId, String namespace);

    boolean existsByClusterIdAndNamespaceAndModelName(Long clusterId, String namespace, String modelName);

    void deleteByClusterIdAndNamespaceAndModelName(Long clusterId, String namespace, String modelName);
}
