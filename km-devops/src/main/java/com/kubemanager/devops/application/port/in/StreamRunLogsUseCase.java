package com.kubemanager.devops.application.port.in;

import reactor.core.publisher.Flux;

public interface StreamRunLogsUseCase {

    Flux<String> streamLogs(Long pipelineId, Long runId, String taskName);
}
