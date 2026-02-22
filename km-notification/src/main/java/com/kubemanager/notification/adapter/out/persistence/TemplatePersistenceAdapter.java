package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.application.port.out.TemplatePersistencePort;
import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.NotificationTemplate;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TemplatePersistenceAdapter implements TemplatePersistencePort {

    private final NotificationTemplateRepository templateRepository;

    @Override
    public Optional<NotificationTemplate> findByEventTypeAndChannelType(String eventType, ChannelType channelType) {
        return templateRepository.findByEventTypeAndChannelType(eventType, channelType)
                .map(this::toTemplateDomain);
    }

    private NotificationTemplate toTemplateDomain(NotificationTemplateEntity entity) {
        if (entity == null) return null;
        return new NotificationTemplate(
                entity.getId(),
                entity.getName(),
                entity.getEventType(),
                entity.getChannelType(),
                entity.getTitleTemplate(),
                entity.getBodyTemplate(),
                entity.isDefault(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
