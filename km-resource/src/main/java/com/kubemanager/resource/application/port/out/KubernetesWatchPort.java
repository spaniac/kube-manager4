package com.kubemanager.resource.application.port.out;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface KubernetesWatchPort {

    void watchResources(KubernetesClient client, String resourceType, String namespace,
                        String labelSelector, String resourceVersion, SseEmitter emitter);
}
