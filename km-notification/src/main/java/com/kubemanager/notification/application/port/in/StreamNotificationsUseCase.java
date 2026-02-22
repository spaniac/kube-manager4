package com.kubemanager.notification.application.port.in;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

public interface StreamNotificationsUseCase {

    SseEmitter subscribe(Long userId);

    void removeEmitter(Long userId);
}
