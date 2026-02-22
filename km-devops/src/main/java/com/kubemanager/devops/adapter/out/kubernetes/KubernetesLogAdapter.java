package com.kubemanager.devops.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.devops.application.port.out.KubernetesLogPort;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesLogAdapter implements KubernetesLogPort {

    private final ClusterClientRegistry clusterClientRegistry;

    @Override
    public Flux<String> streamTaskRunLogs(Long clusterId, String namespace, String runName, String taskName) {
        return Flux.create(sink -> {
            try {
                KubernetesClient client = clusterClientRegistry.getClient(String.valueOf(clusterId));

                String podName = taskName != null ? runName + "-" + taskName + "-pod" : runName + "-pod";

                String logs = client.pods()
                        .inNamespace(namespace)
                        .withName(podName)
                        .getLog();

                if (logs != null) {
                    for (String line : logs.split("\n")) {
                        sink.next(line);
                    }
                }
                sink.complete();
            } catch (Exception e) {
                log.error("Failed to stream logs for run={}, task={}: {}", runName, taskName, e.getMessage());
                sink.error(e);
            }
        });
    }
}
