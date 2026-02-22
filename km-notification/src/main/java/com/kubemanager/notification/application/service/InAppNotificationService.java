package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.in.GetUserNotificationsUseCase;
import com.kubemanager.notification.application.port.in.MarkAsReadUseCase;
import com.kubemanager.notification.application.port.in.StreamNotificationsUseCase;
import com.kubemanager.notification.application.port.out.InAppNotificationPersistencePort;
import com.kubemanager.notification.application.port.out.InAppNotificationPort;
import com.kubemanager.notification.domain.exception.NotificationErrorCode;
import com.kubemanager.notification.domain.model.InAppNotification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class InAppNotificationService implements GetUserNotificationsUseCase,
        MarkAsReadUseCase, StreamNotificationsUseCase, InAppNotificationPort {

    private static final long SSE_TIMEOUT = 30 * 60 * 1000L; // 30 minutes

    private final InAppNotificationPersistencePort inAppNotificationPersistencePort;
    private final Map<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InAppNotification> getUserNotifications(Long userId, Pageable pageable) {
        var page = inAppNotificationPersistencePort.findByUserId(userId, pageable);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return inAppNotificationPersistencePort.countUnreadByUserId(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        inAppNotificationPersistencePort.findById(notificationId)
                .filter(n -> n.userId().equals(userId))
                .orElseThrow(() -> new NotFoundException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));

        inAppNotificationPersistencePort.markAsRead(notificationId);
        log.debug("Notification marked as read: id={}, userId={}", notificationId, userId);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        inAppNotificationPersistencePort.markAllAsReadByUserId(userId);
        log.debug("All notifications marked as read for userId={}", userId);
    }

    @Override
    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT);

        emitter.onCompletion(() -> {
            emitters.remove(userId);
            log.debug("SSE connection completed for userId={}", userId);
        });
        emitter.onTimeout(() -> {
            emitters.remove(userId);
            log.debug("SSE connection timed out for userId={}", userId);
        });
        emitter.onError(e -> {
            emitters.remove(userId);
            log.debug("SSE connection error for userId={}: {}", userId, e.getMessage());
        });

        emitters.put(userId, emitter);
        log.debug("SSE connection established for userId={}", userId);

        // Send initial unread count
        try {
            long unreadCount = inAppNotificationPersistencePort.countUnreadByUserId(userId);
            emitter.send(SseEmitter.event()
                    .name("badge")
                    .data(Map.of("unreadCount", unreadCount)));
        } catch (IOException e) {
            log.warn("Failed to send initial badge to userId={}: {}", userId, e.getMessage());
        }

        return emitter;
    }

    @Override
    public void removeEmitter(Long userId) {
        SseEmitter emitter = emitters.remove(userId);
        if (emitter != null) {
            emitter.complete();
        }
    }

    @Override
    public void pushToUser(Long userId, InAppNotification notification) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(notification));

                long unreadCount = inAppNotificationPersistencePort.countUnreadByUserId(userId);
                emitter.send(SseEmitter.event()
                        .name("badge")
                        .data(Map.of("unreadCount", unreadCount)));
            } catch (IOException e) {
                log.warn("Failed to push notification to userId={}: {}", userId, e.getMessage());
                emitters.remove(userId);
            }
        }
    }
}
