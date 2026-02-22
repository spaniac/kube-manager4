package com.kubemanager.notification.application.port.in;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.notification.domain.model.InAppNotification;

import org.springframework.data.domain.Pageable;

public interface GetUserNotificationsUseCase {

    PageResponse<InAppNotification> getUserNotifications(Long userId, Pageable pageable);

    long getUnreadCount(Long userId);
}
