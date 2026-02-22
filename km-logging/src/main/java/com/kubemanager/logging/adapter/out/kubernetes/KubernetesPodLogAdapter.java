package com.kubemanager.logging.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.client.ClusterClientFactory;
import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.logging.application.port.out.KubernetesPodLogPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.dsl.ContainerResource;
import io.fabric8.kubernetes.client.dsl.PodResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesPodLogAdapter implements KubernetesPodLogPort {

    private final ClusterClientFactory clientFactory;
    private final KubernetesExceptionMapper exceptionMapper;

    @Override
    public String getPodLogs(String kubeconfig, String namespace, String podName,
                              String container, Integer tailLines, Integer sinceSeconds) {
        try (KubernetesClient client = clientFactory.create(kubeconfig)) {
            PodResource podOp = client.pods().inNamespace(namespace).withName(podName);

            ContainerResource containerOp = (container != null && !container.isBlank())
                    ? podOp.inContainer(container) : podOp;

            if (tailLines != null) {
                return containerOp.tailingLines(tailLines).getLog();
            } else {
                return containerOp.getLog();
            }
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }
}
