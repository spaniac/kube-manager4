package com.kubemanager.notification.adapter.in.sse;

import com.kubemanager.common.web.context.UserContext;
import com.kubemanager.notification.application.port.in.StreamNotificationsUseCase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/notifications/me")
@RequiredArgsConstructor
@Slf4j
public class NotificationSseController {

    private final StreamNotificationsUseCase streamNotificationsUseCase;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        var userContext = UserContext.current();
        Long userId = userContext != null ? Long.parseLong(userContext.userId()) : 0L;
        log.info("SSE stream requested for userId={}", userId);
        return streamNotificationsUseCase.subscribe(userId);
    }
}
