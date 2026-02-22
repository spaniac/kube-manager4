package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.domain.model.InAppNotification;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InAppNotificationEntityMapper {

    default InAppNotification toDomain(InAppNotificationEntity entity) {
        if (entity == null) return null;
        return new InAppNotification(
                entity.getId(),
                entity.getUserId(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getSeverity(),
                entity.getEventType(),
                entity.getLink(),
                entity.isRead(),
                entity.getCreatedAt()
        );
    }

    default InAppNotificationEntity toEntity(InAppNotification domain) {
        if (domain == null) return null;
        return InAppNotificationEntity.builder()
                .id(domain.id())
                .userId(domain.userId())
                .title(domain.title())
                .message(domain.message())
                .severity(domain.severity())
                .eventType(domain.eventType())
                .link(domain.link())
                .read(domain.read())
                .createdAt(domain.createdAt())
                .build();
    }
}
