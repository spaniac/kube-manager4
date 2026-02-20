package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.resource.application.port.in.GetPodLogsUseCase;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}/pods/{name}/logs")
@RequiredArgsConstructor
public class PodLogController {

    private final GetPodLogsUseCase getPodLogsUseCase;

    @GetMapping
    public ApiResponse<String> getPodLogs(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String name,
            @RequestParam(required = false) String container,
            @RequestParam(required = false) Integer tailLines,
            @RequestParam(required = false) Integer sinceSeconds,
            @RequestParam(required = false, defaultValue = "false") boolean timestamps,
            @RequestParam(required = false, defaultValue = "false") boolean previous) {
        var command = new GetPodLogsUseCase.PodLogCommand(
                clusterId, ns, name, container, tailLines, sinceSeconds, timestamps, previous);
        var logs = getPodLogsUseCase.getPodLogs(command);
        return ApiResponse.of(logs);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamPodLogs(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String name,
            @RequestParam(required = false) String container,
            @RequestParam(required = false) Integer tailLines) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        var command = new GetPodLogsUseCase.PodLogStreamCommand(
                clusterId, ns, name, container, tailLines);
        getPodLogsUseCase.streamPodLogs(command, emitter);
        return emitter;
    }
}
