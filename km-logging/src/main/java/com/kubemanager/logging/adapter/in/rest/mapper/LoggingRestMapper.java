package com.kubemanager.logging.adapter.in.rest.mapper;

import com.kubemanager.logging.adapter.in.rest.dto.AuditLogResponse;
import com.kubemanager.logging.adapter.in.rest.dto.HistogramBucketResponse;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase.HistogramBucket;
import com.kubemanager.logging.domain.model.AuditLog;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoggingRestMapper {

    default AuditLogResponse toResponse(AuditLog auditLog) {
        if (auditLog == null) return null;
        return new AuditLogResponse(
                auditLog.id(),
                auditLog.userId(),
                auditLog.username(),
                auditLog.clusterId(),
                auditLog.clusterName(),
                auditLog.action(),
                auditLog.resourceType(),
                auditLog.resourceName(),
                auditLog.namespace(),
                auditLog.requestBody(),
                auditLog.responseCode(),
                auditLog.ipAddress(),
                auditLog.userAgent(),
                auditLog.traceId(),
                auditLog.durationMs(),
                auditLog.createdAt()
        );
    }

    default HistogramBucketResponse toResponse(HistogramBucket bucket) {
        if (bucket == null) return null;
        return new HistogramBucketResponse(
                bucket.timestamp(),
                bucket.count()
        );
    }
}
