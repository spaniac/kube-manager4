package com.kubemanager.edge.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.edge.adapter.in.rest.dto.CloudStreamStatusResponse;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.GetCloudStreamStatusUseCase;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/edge/cloudstream")
@RequiredArgsConstructor
public class CloudStreamController {

    private final GetCloudStreamStatusUseCase getCloudStreamStatusUseCase;
    private final EdgeRestMapper mapper;

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<CloudStreamStatusResponse>> getStatus(
            @RequestParam Long clusterId) {

        var status = getCloudStreamStatusUseCase.getStatus(clusterId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toCloudStreamResponse(status)));
    }
}
