package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.common.core.util.JsonUtils;
import com.kubemanager.notification.domain.model.NotificationChannel;

import org.mapstruct.Mapper;

import java.util.Map;

@Mapper(componentModel = "spring")
public interface ChannelEntityMapper {

    default NotificationChannel toDomain(NotificationChannelEntity entity) {
        if (entity == null) return null;
        return new NotificationChannel(
                entity.getId(),
                entity.getName(),
                entity.getChannelType(),
                deserializeConfig(entity.getConfigEncrypted()),
                entity.isEnabled(),
                entity.isVerified(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default NotificationChannelEntity toEntity(NotificationChannel domain) {
        if (domain == null) return null;
        return NotificationChannelEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .channelType(domain.type())
                .configEncrypted(serializeConfig(domain.config()))
                .enabled(domain.enabled())
                .verified(domain.verified())
                .createdBy(domain.createdBy())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> deserializeConfig(String json) {
        if (json == null || json.isBlank()) return Map.of();
        return JsonUtils.fromJson(json, Map.class);
    }

    private static String serializeConfig(Map<String, String> config) {
        if (config == null || config.isEmpty()) return "{}";
        return JsonUtils.toJson(config);
    }
}
