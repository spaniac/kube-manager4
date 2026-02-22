package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.NotificationTemplate;

import java.util.Optional;

public interface TemplatePersistencePort {

    Optional<NotificationTemplate> findByEventTypeAndChannelType(String eventType, ChannelType channelType);
}
