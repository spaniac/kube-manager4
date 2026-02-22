package com.kubemanager.edge.adapter.out.persistence.repository;

import com.kubemanager.edge.adapter.out.persistence.entity.DeviceMetadataEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceMetadataRepository extends JpaRepository<DeviceMetadataEntity, Long> {

    Optional<DeviceMetadataEntity> findByClusterIdAndNamespaceAndDeviceName(
            Long clusterId, String namespace, String deviceName);

    List<DeviceMetadataEntity> findByClusterIdAndNamespace(Long clusterId, String namespace);

    boolean existsByClusterIdAndNamespaceAndDeviceName(Long clusterId, String namespace, String deviceName);

    void deleteByClusterIdAndNamespaceAndDeviceName(Long clusterId, String namespace, String deviceName);
}
