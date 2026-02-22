package com.kubemanager.edge.adapter.out.persistence;

import com.kubemanager.edge.adapter.out.persistence.mapper.EdgePersistenceMapper;
import com.kubemanager.edge.adapter.out.persistence.repository.DeviceMetadataRepository;
import com.kubemanager.edge.application.port.out.DevicePersistencePort;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DevicePersistenceAdapter implements DevicePersistencePort {

    private final DeviceMetadataRepository repository;
    private final EdgePersistenceMapper mapper;

    @Override
    public DeviceMeta save(DeviceMeta meta) {
        var entity = mapper.toDeviceEntity(meta);
        var saved = repository.save(entity);
        return mapper.toDeviceMeta(saved);
    }

    @Override
    public Optional<DeviceMeta> findByClusterIdAndNamespaceAndDeviceName(
            Long clusterId, String namespace, String deviceName) {
        return repository.findByClusterIdAndNamespaceAndDeviceName(clusterId, namespace, deviceName)
                .map(mapper::toDeviceMeta);
    }

    @Override
    public List<DeviceMeta> findByClusterIdAndNamespace(Long clusterId, String namespace) {
        return repository.findByClusterIdAndNamespace(clusterId, namespace).stream()
                .map(mapper::toDeviceMeta)
                .toList();
    }

    @Override
    public boolean existsByClusterIdAndNamespaceAndDeviceName(
            Long clusterId, String namespace, String deviceName) {
        return repository.existsByClusterIdAndNamespaceAndDeviceName(clusterId, namespace, deviceName);
    }

    @Override
    public void deleteByClusterIdAndNamespaceAndDeviceName(
            Long clusterId, String namespace, String deviceName) {
        repository.deleteByClusterIdAndNamespaceAndDeviceName(clusterId, namespace, deviceName);
    }
}
