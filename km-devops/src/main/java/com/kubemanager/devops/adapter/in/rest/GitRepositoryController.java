package com.kubemanager.devops.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.CreateCredentialRequest;
import com.kubemanager.devops.adapter.in.rest.dto.CreateGitRepositoryRequest;
import com.kubemanager.devops.adapter.in.rest.dto.CredentialResponse;
import com.kubemanager.devops.adapter.in.rest.dto.GitRepositoryResponse;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.ManageCredentialUseCase;
import com.kubemanager.devops.application.port.in.ManageGitRepositoryUseCase;
import com.kubemanager.devops.domain.model.CredentialType;
import com.kubemanager.devops.domain.model.GitProvider;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/devops")
@RequiredArgsConstructor
public class GitRepositoryController {

    private final ManageGitRepositoryUseCase manageGitRepositoryUseCase;
    private final ManageCredentialUseCase manageCredentialUseCase;
    private final DevopsRestMapper mapper;

    @PostMapping("/git-repositories")
    public ResponseEntity<ApiResponse<GitRepositoryResponse>> createRepository(
            @Valid @RequestBody CreateGitRepositoryRequest request) {

        var command = new ManageGitRepositoryUseCase.CreateGitRepositoryCommand(
                request.name(),
                request.url(),
                GitProvider.valueOf(request.provider()),
                request.defaultBranch(),
                request.credentialId(),
                request.workspaceId()
        );

        var repo = manageGitRepositoryUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(repo)));
    }

    @GetMapping("/git-repositories")
    public ResponseEntity<ApiResponse<PageResponse<GitRepositoryResponse>>> listRepositories(
            @RequestParam(required = false) Long workspaceId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {

        var pageRequest = new PageRequest(page, size, sort, null);
        var result = manageGitRepositoryUseCase.list(pageRequest, workspaceId);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.of(mapped));
    }

    @DeleteMapping("/git-repositories/{repoId}")
    public ResponseEntity<Void> deleteRepository(@PathVariable Long repoId) {
        manageGitRepositoryUseCase.delete(repoId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/credentials")
    public ResponseEntity<ApiResponse<CredentialResponse>> createCredential(
            @Valid @RequestBody CreateCredentialRequest request) {

        var command = new ManageCredentialUseCase.CreateCredentialCommand(
                request.name(),
                request.workspaceId(),
                CredentialType.valueOf(request.credentialType()),
                request.data(),
                request.createdBy()
        );

        var credential = manageCredentialUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(credential)));
    }

    @GetMapping("/credentials")
    public ResponseEntity<ApiResponse<PageResponse<CredentialResponse>>> listCredentials(
            @RequestParam(required = false) Long workspaceId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {

        var pageRequest = new PageRequest(page, size, sort, null);
        var result = manageCredentialUseCase.list(pageRequest, workspaceId);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.of(mapped));
    }

    @DeleteMapping("/credentials/{credentialId}")
    public ResponseEntity<Void> deleteCredential(@PathVariable Long credentialId) {
        manageCredentialUseCase.delete(credentialId);
        return ResponseEntity.noContent().build();
    }
}
