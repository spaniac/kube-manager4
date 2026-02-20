package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.WatchEvent;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface WatchResourcesUseCase {

    record WatchCommand(
            String clusterId,
            String resourceType,
            String namespace,
            String labelSelector,
            String resourceVersion
    ) {}

    void watchResources(WatchCommand command, SseEmitter emitter);
}
