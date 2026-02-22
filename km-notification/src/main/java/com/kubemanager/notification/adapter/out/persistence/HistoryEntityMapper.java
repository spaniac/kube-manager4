package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.domain.model.NotificationHistory;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HistoryEntityMapper {

    default NotificationHistory toDomain(NotificationHistoryEntity entity) {
        if (entity == null) return null;
        return new NotificationHistory(
                entity.getId(),
                entity.getChannelId(),
                entity.getChannelName(),
                entity.getChannelType(),
                entity.getEventType(),
                entity.getEventSource(),
                entity.getSeverity(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getMetadata(),
                entity.getStatus(),
                entity.getErrorMessage(),
                entity.getRetryCount(),
                entity.getSentAt(),
                entity.getCreatedAt()
        );
    }

    default NotificationHistoryEntity toEntity(NotificationHistory domain) {
        if (domain == null) return null;
        return NotificationHistoryEntity.builder()
                .id(domain.id())
                .channelId(domain.channelId())
                .channelName(domain.channelName())
                .channelType(domain.channelType())
                .eventType(domain.eventType())
                .eventSource(domain.eventSource())
                .severity(domain.severity())
                .title(domain.title())
                .message(domain.message())
                .metadata(domain.metadata())
                .status(domain.status())
                .errorMessage(domain.errorMessage())
                .retryCount(domain.retryCount())
                .sentAt(domain.sentAt())
                .createdAt(domain.createdAt())
                .build();
    }
}
