package com.kubemanager.edge.adapter.out.persistence.mapper;

import com.kubemanager.edge.adapter.out.persistence.entity.DeviceMetadataEntity;
import com.kubemanager.edge.adapter.out.persistence.entity.DeviceModelMetadataEntity;
import com.kubemanager.edge.adapter.out.persistence.entity.EdgeNodeMetadataEntity;
import com.kubemanager.edge.application.port.out.DeviceModelPersistencePort;
import com.kubemanager.edge.application.port.out.DevicePersistencePort;
import com.kubemanager.edge.domain.model.EdgeNodeMetadata;

import org.mapstruct.Mapper;

import java.util.Collections;

@Mapper(componentModel = "spring")
public interface EdgePersistenceMapper {

    default EdgeNodeMetadata toDomain(EdgeNodeMetadataEntity entity) {
        if (entity == null) return null;
        return new EdgeNodeMetadata(
                entity.getId(),
                entity.getNodeName(),
                entity.getClusterId(),
                entity.getRegion(),
                entity.getLocation(),
                entity.getDescription(),
                entity.getTags() != null ? entity.getTags() : Collections.emptyList(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default EdgeNodeMetadataEntity toEntity(EdgeNodeMetadata domain) {
        if (domain == null) return null;
        return EdgeNodeMetadataEntity.builder()
                .id(domain.id())
                .nodeName(domain.nodeName())
                .clusterId(domain.clusterId())
                .region(domain.region())
                .location(domain.location())
                .description(domain.description())
                .tags(domain.tags() != null ? domain.tags() : Collections.emptyList())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default DeviceModelPersistencePort.DeviceModelMeta toDeviceModelMeta(DeviceModelMetadataEntity entity) {
        if (entity == null) return null;
        return new DeviceModelPersistencePort.DeviceModelMeta(
                entity.getId(),
                entity.getModelName(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getProtocol(),
                entity.getPropertyCount()
        );
    }

    default DeviceModelMetadataEntity toDeviceModelEntity(DeviceModelPersistencePort.DeviceModelMeta meta) {
        if (meta == null) return null;
        return DeviceModelMetadataEntity.builder()
                .id(meta.id())
                .modelName(meta.modelName())
                .clusterId(meta.clusterId())
                .namespace(meta.namespace())
                .displayName(meta.displayName())
                .description(meta.description())
                .protocol(meta.protocol())
                .propertyCount(meta.propertyCount())
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();
    }

    default DevicePersistencePort.DeviceMeta toDeviceMeta(DeviceMetadataEntity entity) {
        if (entity == null) return null;
        return new DevicePersistencePort.DeviceMeta(
                entity.getId(),
                entity.getDeviceName(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.getModelId(),
                entity.getEdgeNodeName(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getLocation(),
                entity.getTags() != null ? entity.getTags() : Collections.emptyList(),
                entity.getLastStatus(),
                entity.getLastStatusAt()
        );
    }

    default DeviceMetadataEntity toDeviceEntity(DevicePersistencePort.DeviceMeta meta) {
        if (meta == null) return null;
        return DeviceMetadataEntity.builder()
                .id(meta.id())
                .deviceName(meta.deviceName())
                .clusterId(meta.clusterId())
                .namespace(meta.namespace())
                .modelId(meta.modelId())
                .edgeNodeName(meta.edgeNodeName())
                .displayName(meta.displayName())
                .description(meta.description())
                .location(meta.location())
                .tags(meta.tags() != null ? meta.tags() : Collections.emptyList())
                .lastStatus(meta.lastStatus())
                .lastStatusAt(meta.lastStatusAt())
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();
    }
}
