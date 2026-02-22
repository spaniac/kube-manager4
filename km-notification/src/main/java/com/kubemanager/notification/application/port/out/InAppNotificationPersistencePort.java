package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.InAppNotification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface InAppNotificationPersistencePort {

    InAppNotification save(InAppNotification notification);

    Optional<InAppNotification> findById(Long id);

    Page<InAppNotification> findByUserId(Long userId, Pageable pageable);

    long countUnreadByUserId(Long userId);

    void markAsRead(Long id);

    void markAllAsReadByUserId(Long userId);
}
