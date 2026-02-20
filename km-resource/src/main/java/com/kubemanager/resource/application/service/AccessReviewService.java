package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.CheckAccessUseCase;
import com.kubemanager.resource.application.port.out.ClusterClientPort;
import com.kubemanager.resource.application.port.out.KubernetesAuthzPort;
import com.kubemanager.resource.domain.model.AccessReviewResult;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccessReviewService implements CheckAccessUseCase {

    private final ClusterClientPort clusterClientPort;
    private final KubernetesAuthzPort kubernetesAuthzPort;

    @Override
    public AccessReviewResult checkAccess(AccessReviewCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        return kubernetesAuthzPort.checkAccess(
                client, command.namespace(), command.resource(),
                command.verb(), command.group());
    }
}
