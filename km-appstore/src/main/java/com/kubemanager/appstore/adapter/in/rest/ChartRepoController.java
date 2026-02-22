package com.kubemanager.appstore.adapter.in.rest;

import com.kubemanager.appstore.adapter.in.rest.dto.ChartRepoResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.CreateChartRepoRequest;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.ManageChartRepoUseCase;
import com.kubemanager.appstore.application.port.in.SyncChartRepoUseCase;
import com.kubemanager.common.core.dto.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appstore/repositories")
@RequiredArgsConstructor
public class ChartRepoController {

    private final ManageChartRepoUseCase manageChartRepoUseCase;
    private final SyncChartRepoUseCase syncChartRepoUseCase;
    private final AppstoreRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChartRepoResponse>>> listRepos() {
        var repos = manageChartRepoUseCase.listAll();
        var response = repos.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ChartRepoResponse>> createRepo(
            @Valid @RequestBody CreateChartRepoRequest request) {

        var command = new ManageChartRepoUseCase.CreateChartRepoCommand(
                request.name(),
                request.url(),
                request.repoType() != null ? request.repoType() : "HELM",
                request.credential()
        );
        var repo = manageChartRepoUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(repo)));
    }

    @DeleteMapping("/{repoId}")
    public ResponseEntity<Void> deleteRepo(@PathVariable Long repoId) {
        manageChartRepoUseCase.delete(repoId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{repoId}/sync")
    public ResponseEntity<Void> syncRepo(@PathVariable Long repoId) {
        syncChartRepoUseCase.sync(repoId);
        return ResponseEntity.accepted().build();
    }
}
