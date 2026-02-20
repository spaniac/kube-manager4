package com.kubemanager.resource.application.port.out;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface KubernetesLogPort {

    String getPodLogs(KubernetesClient client, String namespace, String podName,
                      String container, Integer tailLines, Integer sinceSeconds,
                      boolean timestamps, boolean previous);

    void streamPodLogs(KubernetesClient client, String namespace, String podName,
                       String container, Integer tailLines, SseEmitter emitter);
}
