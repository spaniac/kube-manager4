package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.resource.application.port.out.KubernetesExecPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.dsl.ExecWatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesExecAdapter implements KubernetesExecPort {

    private final KubernetesExceptionMapper exceptionMapper;
    private final ConcurrentHashMap<String, ExecWatch> activeExecs = new ConcurrentHashMap<>();

    @Override
    public void exec(KubernetesClient client, String namespace, String podName,
                     String container, String shell, WebSocketSession session) {
        try {
            String resolvedShell = (shell != null && !shell.isBlank()) ? shell : "/bin/sh";
            String resolvedContainer = (container != null && !container.isBlank()) ? container : null;

            PipedOutputStream stdinPipe = new PipedOutputStream();
            PipedInputStream stdinInput = new PipedInputStream(stdinPipe);

            var execBuilder = client.pods()
                    .inNamespace(namespace)
                    .withName(podName);

            var containerExec = (resolvedContainer != null)
                    ? execBuilder.inContainer(resolvedContainer)
                    : execBuilder;

            ExecWatch execWatch = containerExec
                    .redirectingInput()
                    .redirectingOutput()
                    .redirectingError()
                    .withTTY()
                    .exec(resolvedShell);

            activeExecs.put(session.getId(), execWatch);

            // Stream stdout to WebSocket
            Thread.startVirtualThread(() -> {
                try {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = execWatch.getOutput().read(buffer)) != -1) {
                        if (session.isOpen()) {
                            session.sendMessage(new TextMessage(
                                    new String(buffer, 0, bytesRead, StandardCharsets.UTF_8)));
                        } else {
                            break;
                        }
                    }
                } catch (IOException e) {
                    log.debug("Exec output stream ended: {}", e.getMessage());
                } finally {
                    cleanup(session.getId());
                }
            });

            // Stream stderr to WebSocket
            Thread.startVirtualThread(() -> {
                try {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = execWatch.getError().read(buffer)) != -1) {
                        if (session.isOpen()) {
                            session.sendMessage(new TextMessage(
                                    new String(buffer, 0, bytesRead, StandardCharsets.UTF_8)));
                        } else {
                            break;
                        }
                    }
                } catch (IOException e) {
                    log.debug("Exec error stream ended: {}", e.getMessage());
                }
            });

        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        } catch (IOException e) {
            log.error("Failed to setup exec streams", e);
        }
    }

    public void sendInput(String sessionId, String input) {
        ExecWatch execWatch = activeExecs.get(sessionId);
        if (execWatch != null) {
            try {
                OutputStream stdin = execWatch.getInput();
                stdin.write(input.getBytes(StandardCharsets.UTF_8));
                stdin.flush();
            } catch (IOException e) {
                log.error("Failed to send input to exec: {}", e.getMessage());
            }
        }
    }

    public void cleanup(String sessionId) {
        ExecWatch execWatch = activeExecs.remove(sessionId);
        if (execWatch != null) {
            execWatch.close();
        }
    }
}
