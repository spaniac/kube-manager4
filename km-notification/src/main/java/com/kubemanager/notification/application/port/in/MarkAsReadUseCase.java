package com.kubemanager.notification.application.port.in;

public interface MarkAsReadUseCase {

    void markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);
}
