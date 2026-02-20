package com.kubemanager.resource.application.port.in;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface GetPodLogsUseCase {

    record PodLogCommand(
            String clusterId,
            String namespace,
            String podName,
            String container,
            Integer tailLines,
            Integer sinceSeconds,
            boolean timestamps,
            boolean previous
    ) {}

    record PodLogStreamCommand(
            String clusterId,
            String namespace,
            String podName,
            String container,
            Integer tailLines
    ) {}

    String getPodLogs(PodLogCommand command);

    void streamPodLogs(PodLogStreamCommand command, SseEmitter emitter);
}
