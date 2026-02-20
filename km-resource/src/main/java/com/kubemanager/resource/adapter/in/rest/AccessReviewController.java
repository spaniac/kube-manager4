package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.resource.adapter.in.rest.dto.AccessReviewRequest;
import com.kubemanager.resource.adapter.in.rest.dto.AccessReviewResponse;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.CheckAccessUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/k8s")
@RequiredArgsConstructor
public class AccessReviewController {

    private final CheckAccessUseCase checkAccessUseCase;
    private final ResourceMapper resourceMapper;

    @PostMapping("/access-review")
    public ApiResponse<AccessReviewResponse> checkAccess(
            @PathVariable String clusterId,
            @Valid @RequestBody AccessReviewRequest request) {
        var command = new CheckAccessUseCase.AccessReviewCommand(
                clusterId, request.namespace(), request.resource(),
                request.verb(), request.group());
        var result = checkAccessUseCase.checkAccess(command);
        return ApiResponse.of(resourceMapper.toAccessReviewResponse(result));
    }
}
