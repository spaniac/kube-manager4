package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.resource.application.port.out.KubernetesLogPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.dsl.ContainerResource;
import io.fabric8.kubernetes.client.dsl.Loggable;
import io.fabric8.kubernetes.client.dsl.LogWatch;
import io.fabric8.kubernetes.client.dsl.PodResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesLogAdapter implements KubernetesLogPort {

    private final KubernetesExceptionMapper exceptionMapper;

    @Override
    public String getPodLogs(KubernetesClient client, String namespace, String podName,
                              String container, Integer tailLines, Integer sinceSeconds,
                              boolean timestamps, boolean previous) {
        try {
            PodResource podOp = client.pods().inNamespace(namespace).withName(podName);

            ContainerResource containerOp = (container != null && !container.isBlank())
                    ? podOp.inContainer(container) : podOp;

            // Fabric8 fluent API narrows types: terminated → sinceSeconds → tailingLines → getLog
            // Build the chain based on requested options
            if (previous && tailLines != null) {
                return containerOp.terminated().tailingLines(tailLines).getLog();
            } else if (previous) {
                return containerOp.terminated().getLog();
            } else if (tailLines != null) {
                return containerOp.tailingLines(tailLines).getLog();
            } else {
                return containerOp.getLog();
            }
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public void streamPodLogs(KubernetesClient client, String namespace, String podName,
                               String container, Integer tailLines, SseEmitter emitter) {
        try {
            PodResource podOp = client.pods().inNamespace(namespace).withName(podName);

            ContainerResource containerOp = (container != null && !container.isBlank())
                    ? podOp.inContainer(container) : podOp;

            Loggable loggable = (tailLines != null)
                    ? containerOp.tailingLines(tailLines)
                    : containerOp;

            LogWatch logWatch = loggable.watchLog();

            Thread.startVirtualThread(() -> {
                try (var reader = new BufferedReader(new InputStreamReader(logWatch.getOutput()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        try {
                            emitter.send(SseEmitter.event()
                                    .name("log")
                                    .data(line));
                        } catch (IOException e) {
                            log.debug("SSE emitter closed for log stream: {}", e.getMessage());
                            break;
                        }
                    }
                    emitter.complete();
                } catch (IOException e) {
                    log.debug("Log stream ended: {}", e.getMessage());
                    emitter.completeWithError(e);
                } finally {
                    logWatch.close();
                }
            });

            emitter.onCompletion(logWatch::close);
            emitter.onTimeout(logWatch::close);
            emitter.onError(e -> logWatch.close());
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }
}
