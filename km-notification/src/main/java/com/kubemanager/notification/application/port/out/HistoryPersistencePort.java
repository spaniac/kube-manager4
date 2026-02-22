package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.NotificationHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface HistoryPersistencePort {

    NotificationHistory save(NotificationHistory history);

    Page<NotificationHistory> search(Pageable pageable, String eventType, String status);
}
