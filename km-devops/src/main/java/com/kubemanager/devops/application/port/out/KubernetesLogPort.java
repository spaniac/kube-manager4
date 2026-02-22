package com.kubemanager.devops.application.port.out;

import reactor.core.publisher.Flux;

public interface KubernetesLogPort {

    Flux<String> streamTaskRunLogs(Long clusterId, String namespace, String runName, String taskName);
}
