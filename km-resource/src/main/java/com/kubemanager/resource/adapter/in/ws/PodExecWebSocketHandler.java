package com.kubemanager.resource.adapter.in.ws;

import com.kubemanager.resource.adapter.out.kubernetes.KubernetesExecAdapter;
import com.kubemanager.resource.application.port.in.ExecPodUseCase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class PodExecWebSocketHandler extends TextWebSocketHandler {

    private final ExecPodUseCase execPodUseCase;
    private final KubernetesExecAdapter kubernetesExecAdapter;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        URI uri = session.getUri();
        if (uri == null) {
            log.error("WebSocket session URI is null");
            return;
        }

        // Parse path: /api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/pods/{name}/exec
        String path = uri.getPath();
        String[] segments = path.split("/");
        // Expected: ["", "api", "v1", "clusters", clusterId, "k8s", "namespaces", ns, "pods", name, "exec"]
        if (segments.length < 11) {
            log.error("Invalid WebSocket path: {}", path);
            return;
        }

        String clusterId = segments[4];
        String namespace = segments[7];
        String podName = segments[9];

        Map<String, String> queryParams = UriComponentsBuilder.fromUri(uri).build()
                .getQueryParams().toSingleValueMap();
        String container = queryParams.get("container");
        String shell = queryParams.get("shell");

        var command = new ExecPodUseCase.ExecCommand(
                clusterId, namespace, podName, container, shell);
        execPodUseCase.exec(command, session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        kubernetesExecAdapter.sendInput(session.getId(), message.getPayload());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        kubernetesExecAdapter.cleanup(session.getId());
        log.debug("WebSocket exec session closed: {} ({})", session.getId(), status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket transport error for session {}: {}", session.getId(), exception.getMessage());
        kubernetesExecAdapter.cleanup(session.getId());
    }
}
