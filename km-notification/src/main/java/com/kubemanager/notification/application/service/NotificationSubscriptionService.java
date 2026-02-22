package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.in.ManageSubscriptionUseCase;
import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.application.port.out.SubscriptionPersistencePort;
import com.kubemanager.notification.domain.exception.NotificationErrorCode;
import com.kubemanager.notification.domain.model.NotificationSubscription;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationSubscriptionService implements ManageSubscriptionUseCase {

    private final SubscriptionPersistencePort subscriptionPersistencePort;
    private final ChannelPersistencePort channelPersistencePort;

    @Override
    @Transactional
    public NotificationSubscription create(CreateSubscriptionCommand command) {
        // Verify channel exists
        channelPersistencePort.findById(command.channelId())
                .orElseThrow(() -> new NotFoundException(NotificationErrorCode.CHANNEL_NOT_FOUND));

        // Check for duplicate
        if (subscriptionPersistencePort.existsByUserIdAndEventPatternAndChannelId(
                command.userId(), command.eventPattern(), command.channelId())) {
            throw new ConflictException(NotificationErrorCode.SUBSCRIPTION_DUPLICATE);
        }

        var subscription = new NotificationSubscription(
                null,
                command.userId(),
                command.eventPattern(),
                command.channelId(),
                true,
                Instant.now(),
                Instant.now()
        );

        NotificationSubscription saved = subscriptionPersistencePort.save(subscription);
        log.info("Subscription created: id={}, userId={}, eventPattern={}, channelId={}",
                saved.id(), saved.userId(), saved.eventPattern(), saved.channelId());
        return saved;
    }

    @Override
    @Transactional
    public NotificationSubscription update(UpdateSubscriptionCommand command) {
        var subscription = findSubscription(command.id());

        var updated = new NotificationSubscription(
                subscription.id(),
                subscription.userId(),
                command.eventPattern() != null ? command.eventPattern() : subscription.eventPattern(),
                subscription.channelId(),
                command.enabled() != null ? command.enabled() : subscription.enabled(),
                subscription.createdAt(),
                Instant.now()
        );

        NotificationSubscription saved = subscriptionPersistencePort.save(updated);
        log.info("Subscription updated: id={}", saved.id());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationSubscription> listByUser(Long userId) {
        return subscriptionPersistencePort.findByUserId(userId);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findSubscription(id);
        subscriptionPersistencePort.deleteById(id);
        log.info("Subscription deleted: id={}", id);
    }

    private NotificationSubscription findSubscription(Long id) {
        return subscriptionPersistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(NotificationErrorCode.SUBSCRIPTION_NOT_FOUND));
    }
}
