package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.WatchResourcesUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesWatchPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@Slf4j
@RequiredArgsConstructor
public class WatchService implements WatchResourcesUseCase {

    private final ClusterClientPort clusterClientPort;
    private final KubernetesWatchPort kubernetesWatchPort;

    @Override
    public void watchResources(WatchCommand command, SseEmitter emitter) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        kubernetesWatchPort.watchResources(
                client, command.resourceType(), command.namespace(),
                command.labelSelector(), command.resourceVersion(), emitter);
    }
}
