package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.NotificationSubscription;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPersistencePort {

    NotificationSubscription save(NotificationSubscription subscription);

    Optional<NotificationSubscription> findById(Long id);

    List<NotificationSubscription> findByUserId(Long userId);

    List<NotificationSubscription> findEnabledByEventPattern(String eventType);

    boolean existsByUserIdAndEventPatternAndChannelId(Long userId, String eventPattern, Long channelId);

    void deleteById(Long id);
}
