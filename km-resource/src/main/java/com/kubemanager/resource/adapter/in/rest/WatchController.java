package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.resource.application.port.in.WatchResourcesUseCase;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/watch")
@RequiredArgsConstructor
public class WatchController {

    private final WatchResourcesUseCase watchResourcesUseCase;

    @GetMapping(value = "/{resource}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter watchResources(
            @PathVariable String clusterId,
            @PathVariable String resource,
            @RequestParam(required = false) String namespace,
            @RequestParam(required = false) String labelSelector,
            @RequestParam(required = false) String resourceVersion) {
        SseEmitter emitter = new SseEmitter(0L); // no timeout
        var command = new WatchResourcesUseCase.WatchCommand(
                clusterId, resource, namespace, labelSelector, resourceVersion);
        watchResourcesUseCase.watchResources(command, emitter);
        return emitter;
    }
}
