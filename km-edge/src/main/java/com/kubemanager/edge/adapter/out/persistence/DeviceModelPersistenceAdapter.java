package com.kubemanager.edge.adapter.out.persistence;

import com.kubemanager.edge.adapter.out.persistence.mapper.EdgePersistenceMapper;
import com.kubemanager.edge.adapter.out.persistence.repository.DeviceModelMetadataRepository;
import com.kubemanager.edge.application.port.out.DeviceModelPersistencePort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DeviceModelPersistenceAdapter implements DeviceModelPersistencePort {

    private final DeviceModelMetadataRepository repository;
    private final EdgePersistenceMapper mapper;

    @Override
    public DeviceModelMeta save(DeviceModelMeta meta) {
        var entity = mapper.toDeviceModelEntity(meta);
        var saved = repository.save(entity);
        return mapper.toDeviceModelMeta(saved);
    }

    @Override
    public Optional<DeviceModelMeta> findByClusterIdAndNamespaceAndModelName(
            Long clusterId, String namespace, String modelName) {
        return repository.findByClusterIdAndNamespaceAndModelName(clusterId, namespace, modelName)
                .map(mapper::toDeviceModelMeta);
    }

    @Override
    public List<DeviceModelMeta> findByClusterIdAndNamespace(Long clusterId, String namespace) {
        return repository.findByClusterIdAndNamespace(clusterId, namespace).stream()
                .map(mapper::toDeviceModelMeta)
                .toList();
    }

    @Override
    public boolean existsByClusterIdAndNamespaceAndModelName(
            Long clusterId, String namespace, String modelName) {
        return repository.existsByClusterIdAndNamespaceAndModelName(clusterId, namespace, modelName);
    }

    @Override
    public void deleteByClusterIdAndNamespaceAndModelName(
            Long clusterId, String namespace, String modelName) {
        repository.deleteByClusterIdAndNamespaceAndModelName(clusterId, namespace, modelName);
    }
}
