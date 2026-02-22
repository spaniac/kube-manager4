package com.kubemanager.notification.adapter.out.persistence;

import com.kubemanager.notification.application.port.out.InAppNotificationPersistencePort;
import com.kubemanager.notification.domain.model.InAppNotification;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class InAppNotificationPersistenceAdapter implements InAppNotificationPersistencePort {

    private final InAppNotificationRepository repository;
    private final InAppNotificationEntityMapper mapper;

    @Override
    public InAppNotification save(InAppNotification notification) {
        var entity = mapper.toEntity(notification);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<InAppNotification> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Page<InAppNotification> findByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable)
                .map(mapper::toDomain);
    }

    @Override
    public long countUnreadByUserId(Long userId) {
        return repository.countByUserIdAndReadFalse(userId);
    }

    @Override
    public void markAsRead(Long id) {
        repository.markAsRead(id);
    }

    @Override
    public void markAllAsReadByUserId(Long userId) {
        repository.markAllAsReadByUserId(userId);
    }
}
