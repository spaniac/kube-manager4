package com.kubemanager.edge.application.port.out;

import java.util.List;
import java.util.Optional;

public interface DeviceModelPersistencePort {

    record DeviceModelMeta(
            Long id,
            String modelName,
            Long clusterId,
            String namespace,
            String displayName,
            String description,
            String protocol,
            int propertyCount
    ) {}

    DeviceModelMeta save(DeviceModelMeta meta);

    Optional<DeviceModelMeta> findByClusterIdAndNamespaceAndModelName(
            Long clusterId, String namespace, String modelName);

    List<DeviceModelMeta> findByClusterIdAndNamespace(Long clusterId, String namespace);

    boolean existsByClusterIdAndNamespaceAndModelName(Long clusterId, String namespace, String modelName);

    void deleteByClusterIdAndNamespaceAndModelName(Long clusterId, String namespace, String modelName);
}
