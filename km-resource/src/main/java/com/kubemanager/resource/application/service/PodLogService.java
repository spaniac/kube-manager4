package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.GetPodLogsUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesLogPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@Slf4j
@RequiredArgsConstructor
public class PodLogService implements GetPodLogsUseCase {

    private final ClusterClientPort clusterClientPort;
    private final KubernetesLogPort kubernetesLogPort;

    @Override
    public String getPodLogs(PodLogCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        return kubernetesLogPort.getPodLogs(
                client, command.namespace(), command.podName(),
                command.container(), command.tailLines(), command.sinceSeconds(),
                command.timestamps(), command.previous());
    }

    @Override
    public void streamPodLogs(PodLogStreamCommand command, SseEmitter emitter) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        kubernetesLogPort.streamPodLogs(
                client, command.namespace(), command.podName(),
                command.container(), command.tailLines(), emitter);
    }
}
