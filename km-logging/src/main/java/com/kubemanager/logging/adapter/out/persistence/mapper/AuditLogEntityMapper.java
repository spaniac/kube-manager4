package com.kubemanager.logging.adapter.out.persistence.mapper;

import com.kubemanager.logging.adapter.out.persistence.entity.AuditLogEntity;
import com.kubemanager.logging.domain.model.AuditLog;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogEntityMapper {

    default AuditLog toDomain(AuditLogEntity entity) {
        if (entity == null) return null;
        return new AuditLog(
                entity.getId(),
                entity.getUserId(),
                entity.getUsername(),
                entity.getClusterId(),
                entity.getClusterName(),
                entity.getAction(),
                entity.getResourceType(),
                entity.getResourceName(),
                entity.getNamespace(),
                entity.getRequestBody(),
                entity.getResponseCode(),
                entity.getIpAddress(),
                entity.getUserAgent(),
                entity.getTraceId(),
                entity.getDurationMs(),
                entity.getCreatedAt()
        );
    }

    default AuditLogEntity toEntity(AuditLog domain) {
        if (domain == null) return null;
        return AuditLogEntity.builder()
                .id(domain.id())
                .userId(domain.userId())
                .username(domain.username())
                .clusterId(domain.clusterId())
                .clusterName(domain.clusterName())
                .action(domain.action())
                .resourceType(domain.resourceType())
                .resourceName(domain.resourceName())
                .namespace(domain.namespace())
                .requestBody(domain.requestBody())
                .responseCode(domain.responseCode())
                .ipAddress(domain.ipAddress())
                .userAgent(domain.userAgent())
                .traceId(domain.traceId())
                .durationMs(domain.durationMs())
                .createdAt(domain.createdAt())
                .build();
    }
}
