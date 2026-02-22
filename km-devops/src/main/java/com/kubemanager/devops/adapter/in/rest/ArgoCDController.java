package com.kubemanager.devops.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.ArgoCDApplicationResponse;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.GetArgoCDAppsUseCase;
import com.kubemanager.devops.application.port.in.SyncArgoCDAppUseCase;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/devops/argocd")
@RequiredArgsConstructor
public class ArgoCDController {

    private final GetArgoCDAppsUseCase getArgoCDAppsUseCase;
    private final SyncArgoCDAppUseCase syncArgoCDAppUseCase;
    private final DevopsRestMapper mapper;

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<PageResponse<ArgoCDApplicationResponse>>> list(
            @RequestParam(required = false) Long workspaceId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {

        var pageRequest = new PageRequest(page, size, sort, null);
        var result = getArgoCDAppsUseCase.list(pageRequest, workspaceId);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.of(mapped));
    }

    @PostMapping("/applications/{appName}/sync")
    public ResponseEntity<ApiResponse<ArgoCDApplicationResponse>> sync(@PathVariable String appName) {
        var app = syncArgoCDAppUseCase.sync(appName);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(app)));
    }
}
