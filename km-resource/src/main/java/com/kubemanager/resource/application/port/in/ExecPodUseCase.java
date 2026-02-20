package com.kubemanager.resource.application.port.in;

import org.springframework.web.socket.WebSocketSession;

public interface ExecPodUseCase {

    record ExecCommand(
            String clusterId,
            String namespace,
            String podName,
            String container,
            String shell
    ) {}

    void exec(ExecCommand command, WebSocketSession session);
}
