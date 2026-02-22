package com.kubemanager.appstore.adapter.in.rest;

import com.kubemanager.appstore.adapter.in.rest.dto.AppReleaseResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.InstallAppRequest;
import com.kubemanager.appstore.adapter.in.rest.dto.UpgradeAppRequest;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.InstallAppUseCase;
import com.kubemanager.appstore.application.port.in.ListReleasesUseCase;
import com.kubemanager.appstore.application.port.in.UninstallAppUseCase;
import com.kubemanager.appstore.application.port.in.UpgradeAppUseCase;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/appstore/releases")
@RequiredArgsConstructor
public class ReleaseController {

    private final InstallAppUseCase installAppUseCase;
    private final UpgradeAppUseCase upgradeAppUseCase;
    private final UninstallAppUseCase uninstallAppUseCase;
    private final ListReleasesUseCase listReleasesUseCase;
    private final AppstoreRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AppReleaseResponse>>> listReleases(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long clusterId,
            @RequestParam(required = false) String namespace) {

        var result = listReleasesUseCase.list(pageRequest, clusterId, namespace);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.ofPage(mapped));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AppReleaseResponse>> installApp(
            @Valid @RequestBody InstallAppRequest request,
            @RequestParam Long installedBy) {

        var command = new InstallAppUseCase.InstallCommand(
                request.chartName(),
                request.chartVersion(),
                request.releaseName(),
                request.clusterId(),
                request.namespace(),
                request.values(),
                installedBy
        );
        var release = installAppUseCase.install(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(release)));
    }

    @GetMapping("/{relName}")
    public ResponseEntity<ApiResponse<AppReleaseResponse>> getReleaseDetail(
            @PathVariable String relName,
            @RequestParam Long clusterId,
            @RequestParam String namespace) {

        var release = listReleasesUseCase.getByName(relName, clusterId, namespace);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(release)));
    }

    @PutMapping("/{relName}")
    public ResponseEntity<ApiResponse<AppReleaseResponse>> upgradeApp(
            @PathVariable String relName,
            @Valid @RequestBody UpgradeAppRequest request) {

        var command = new UpgradeAppUseCase.UpgradeCommand(
                relName,
                request.chartVersion(),
                request.values(),
                request.clusterId(),
                request.namespace()
        );
        var release = upgradeAppUseCase.upgrade(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(release)));
    }

    @DeleteMapping("/{relName}")
    public ResponseEntity<Void> uninstallApp(
            @PathVariable String relName,
            @RequestParam Long clusterId,
            @RequestParam String namespace) {

        uninstallAppUseCase.uninstall(relName, clusterId, namespace);
        return ResponseEntity.noContent().build();
    }
}
