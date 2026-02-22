package com.kubemanager.resource.application.port.out;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.web.socket.WebSocketSession;

public interface KubernetesExecPort {

    void exec(KubernetesClient client, String namespace, String podName,
              String container, String shell, WebSocketSession session);

    void sendInput(String sessionId, String input);

    void cleanup(String sessionId);
}
