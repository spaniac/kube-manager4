package com.kubemanager.notification.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.context.UserContext;
import com.kubemanager.notification.adapter.in.rest.dto.InAppNotificationResponse;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.GetUserNotificationsUseCase;
import com.kubemanager.notification.application.port.in.MarkAsReadUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications/me")
@RequiredArgsConstructor
public class InAppNotificationController {

    private final GetUserNotificationsUseCase getUserNotificationsUseCase;
    private final MarkAsReadUseCase markAsReadUseCase;
    private final NotificationRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<InAppNotificationResponse>>> getMyNotifications(
            @Valid PageRequest pageRequest) {

        Long userId = getCurrentUserId();
        var result = getUserNotificationsUseCase.getUserNotifications(
                userId, pageRequest.toSpringPageable());
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.ofPage(mapped));
    }

    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long notificationId) {
        Long userId = getCurrentUserId();
        markAsReadUseCase.markAsRead(notificationId, userId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        Long userId = getCurrentUserId();
        markAsReadUseCase.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        Long userId = getCurrentUserId();
        long count = getUserNotificationsUseCase.getUnreadCount(userId);
        return ResponseEntity.ok(ApiResponse.of(Map.of("unreadCount", count)));
    }

    private Long getCurrentUserId() {
        var userContext = UserContext.current();
        return userContext != null ? Long.parseLong(userContext.userId()) : 0L;
    }
}
