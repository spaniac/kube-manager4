package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.application.port.out.SubscriptionPersistencePort;
import com.kubemanager.notification.domain.model.NotificationSubscription;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SubscriptionPersistenceAdapter implements SubscriptionPersistencePort {

    private final NotificationSubscriptionRepository subscriptionRepository;

    @Override
    public NotificationSubscription save(NotificationSubscription subscription) {
        var entity = toSubscriptionEntity(subscription);
        var saved = subscriptionRepository.save(entity);
        return toSubscriptionDomain(saved);
    }

    @Override
    public Optional<NotificationSubscription> findById(Long id) {
        return subscriptionRepository.findById(id)
                .map(this::toSubscriptionDomain);
    }

    @Override
    public List<NotificationSubscription> findByUserId(Long userId) {
        return subscriptionRepository.findByUserId(userId).stream()
                .map(this::toSubscriptionDomain)
                .toList();
    }

    @Override
    public List<NotificationSubscription> findEnabledByEventPattern(String eventType) {
        return subscriptionRepository.findEnabledMatchingEvent(eventType).stream()
                .map(this::toSubscriptionDomain)
                .toList();
    }

    @Override
    public boolean existsByUserIdAndEventPatternAndChannelId(Long userId, String eventPattern, Long channelId) {
        return subscriptionRepository.existsByUserIdAndEventPatternAndChannelId(userId, eventPattern, channelId);
    }

    @Override
    public void deleteById(Long id) {
        subscriptionRepository.deleteById(id);
    }

    private NotificationSubscription toSubscriptionDomain(NotificationSubscriptionEntity entity) {
        if (entity == null) return null;
        return new NotificationSubscription(
                entity.getId(),
                entity.getUserId(),
                entity.getEventPattern(),
                entity.getChannelId(),
                entity.isEnabled(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private NotificationSubscriptionEntity toSubscriptionEntity(NotificationSubscription domain) {
        if (domain == null) return null;
        return NotificationSubscriptionEntity.builder()
                .id(domain.id())
                .userId(domain.userId())
                .eventPattern(domain.eventPattern())
                .channelId(domain.channelId())
                .enabled(domain.enabled())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }
}
