package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.InAppNotification;

public interface InAppNotificationPort {

    void pushToUser(Long userId, InAppNotification notification);
}
