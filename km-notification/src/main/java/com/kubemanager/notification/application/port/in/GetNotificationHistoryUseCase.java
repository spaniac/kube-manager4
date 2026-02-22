package com.kubemanager.notification.application.port.in;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.notification.domain.model.NotificationHistory;

import org.springframework.data.domain.Pageable;

public interface GetNotificationHistoryUseCase {

    PageResponse<NotificationHistory> search(Pageable pageable, String eventType, String status);
}
