package com.kubemanager.edge.application.port.out;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DevicePersistencePort {

    record DeviceMeta(
            Long id,
            String deviceName,
            Long clusterId,
            String namespace,
            Long modelId,
            String edgeNodeName,
            String displayName,
            String description,
            String location,
            List<String> tags,
            String lastStatus,
            Instant lastStatusAt
    ) {}

    DeviceMeta save(DeviceMeta meta);

    Optional<DeviceMeta> findByClusterIdAndNamespaceAndDeviceName(
            Long clusterId, String namespace, String deviceName);

    List<DeviceMeta> findByClusterIdAndNamespace(Long clusterId, String namespace);

    boolean existsByClusterIdAndNamespaceAndDeviceName(Long clusterId, String namespace, String deviceName);

    void deleteByClusterIdAndNamespaceAndDeviceName(Long clusterId, String namespace, String deviceName);
}
