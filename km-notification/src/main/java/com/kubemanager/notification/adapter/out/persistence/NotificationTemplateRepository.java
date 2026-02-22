package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.domain.model.ChannelType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplateEntity, Long> {

    Optional<NotificationTemplateEntity> findByEventTypeAndChannelType(String eventType, ChannelType channelType);
}
