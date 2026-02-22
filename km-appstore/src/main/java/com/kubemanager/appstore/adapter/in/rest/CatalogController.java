package com.kubemanager.appstore.adapter.in.rest;

import com.kubemanager.appstore.adapter.in.rest.dto.AppTemplateResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.AppVersionResponse;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.GetAppDetailUseCase;
import com.kubemanager.appstore.application.port.in.SearchCatalogUseCase;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appstore/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final SearchCatalogUseCase searchCatalogUseCase;
    private final GetAppDetailUseCase getAppDetailUseCase;
    private final AppstoreRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AppTemplateResponse>>> searchCatalog(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long repoId) {

        var result = searchCatalogUseCase.search(pageRequest, category, repoId);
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

    @GetMapping("/{appId}")
    public ResponseEntity<ApiResponse<AppTemplateResponse>> getAppDetail(
            @PathVariable Long appId) {

        var template = getAppDetailUseCase.getById(appId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(template)));
    }

    @GetMapping("/{appId}/versions")
    public ResponseEntity<ApiResponse<List<AppVersionResponse>>> getAppVersions(
            @PathVariable Long appId) {

        var versions = getAppDetailUseCase.getVersions(appId);
        var response = versions.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/{appId}/versions/{ver}")
    public ResponseEntity<ApiResponse<AppVersionResponse>> getAppVersion(
            @PathVariable Long appId,
            @PathVariable String ver) {

        var version = getAppDetailUseCase.getVersion(appId, ver);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(version)));
    }
}
