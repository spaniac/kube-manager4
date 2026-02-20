package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.ExecPodUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesExecPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

@Service
@Slf4j
@RequiredArgsConstructor
public class PodExecService implements ExecPodUseCase {

    private final ClusterClientPort clusterClientPort;
    private final KubernetesExecPort kubernetesExecPort;

    @Override
    public void exec(ExecCommand command, WebSocketSession session) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        kubernetesExecPort.exec(
                client, command.namespace(), command.podName(),
                command.container(), command.shell(), session);
    }
}
