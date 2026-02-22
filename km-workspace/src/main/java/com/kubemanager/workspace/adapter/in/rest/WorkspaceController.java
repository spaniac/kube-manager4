package com.kubemanager.workspace.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.AddMemberRequest;
import com.kubemanager.workspace.adapter.in.rest.dto.BindNamespaceRequest;
import com.kubemanager.workspace.adapter.in.rest.dto.CreateWorkspaceRequest;
import com.kubemanager.workspace.adapter.in.rest.dto.NamespaceBindingResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.SetQuotaRequest;
import com.kubemanager.workspace.adapter.in.rest.dto.UpdateWorkspaceRequest;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceMemberResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceQuotaResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceResponse;
import com.kubemanager.workspace.adapter.in.rest.mapper.WorkspaceRestMapper;
import com.kubemanager.workspace.application.port.in.BindNamespaceUseCase;
import com.kubemanager.workspace.application.port.in.CreateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.DeleteWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.GetWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.ListWorkspacesUseCase;
import com.kubemanager.workspace.application.port.in.ManageMemberUseCase;
import com.kubemanager.workspace.application.port.in.ManageQuotaUseCase;
import com.kubemanager.workspace.application.port.in.UpdateWorkspaceUseCase;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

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

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final CreateWorkspaceUseCase createWorkspaceUseCase;
    private final GetWorkspaceUseCase getWorkspaceUseCase;
    private final ListWorkspacesUseCase listWorkspacesUseCase;
    private final UpdateWorkspaceUseCase updateWorkspaceUseCase;
    private final DeleteWorkspaceUseCase deleteWorkspaceUseCase;
    private final ManageMemberUseCase manageMemberUseCase;
    private final BindNamespaceUseCase bindNamespaceUseCase;
    private final ManageQuotaUseCase manageQuotaUseCase;
    private final WorkspaceRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<WorkspaceResponse>>> listWorkspaces(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long userId) {

        var result = listWorkspacesUseCase.list(pageRequest, userId);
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
    public ResponseEntity<ApiResponse<WorkspaceResponse>> createWorkspace(
            @Valid @RequestBody CreateWorkspaceRequest request) {

        var command = new CreateWorkspaceUseCase.CreateWorkspaceCommand(
                request.name(), request.displayName(), request.description(), request.ownerId());
        var workspace = createWorkspaceUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(workspace)));
    }

    @GetMapping("/{workspaceId}")
    public ResponseEntity<ApiResponse<WorkspaceResponse>> getWorkspace(
            @PathVariable Long workspaceId) {

        var workspace = getWorkspaceUseCase.getById(workspaceId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(workspace)));
    }

    @PutMapping("/{workspaceId}")
    public ResponseEntity<ApiResponse<WorkspaceResponse>> updateWorkspace(
            @PathVariable Long workspaceId,
            @Valid @RequestBody UpdateWorkspaceRequest request) {

        var command = new UpdateWorkspaceUseCase.UpdateWorkspaceCommand(
                workspaceId, request.displayName(), request.description());
        var workspace = updateWorkspaceUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(workspace)));
    }

    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long workspaceId) {
        deleteWorkspaceUseCase.delete(workspaceId);
        return ResponseEntity.noContent().build();
    }

    // --- Members ---

    @GetMapping("/{workspaceId}/members")
    public ResponseEntity<ApiResponse<List<WorkspaceMemberResponse>>> listMembers(
            @PathVariable Long workspaceId) {

        var members = manageMemberUseCase.listMembers(workspaceId);
        var response = members.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PostMapping("/{workspaceId}/members")
    public ResponseEntity<ApiResponse<WorkspaceMemberResponse>> addMember(
            @PathVariable Long workspaceId,
            @Valid @RequestBody AddMemberRequest request) {

        var member = manageMemberUseCase.addMember(workspaceId, request.userId(), request.roleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(member)));
    }

    @PutMapping("/{workspaceId}/members/{userId}")
    public ResponseEntity<ApiResponse<WorkspaceMemberResponse>> changeMemberRole(
            @PathVariable Long workspaceId,
            @PathVariable Long userId,
            @Valid @RequestBody AddMemberRequest request) {

        var member = manageMemberUseCase.changeMemberRole(workspaceId, userId, request.roleId());
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(member)));
    }

    @DeleteMapping("/{workspaceId}/members/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long workspaceId,
            @PathVariable Long userId) {

        manageMemberUseCase.removeMember(workspaceId, userId);
        return ResponseEntity.noContent().build();
    }

    // --- Namespace Bindings ---

    @GetMapping("/{workspaceId}/namespaces")
    public ResponseEntity<ApiResponse<List<NamespaceBindingResponse>>> listBindings(
            @PathVariable Long workspaceId) {

        var bindings = bindNamespaceUseCase.listBindings(workspaceId);
        var response = bindings.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PostMapping("/{workspaceId}/namespaces")
    public ResponseEntity<ApiResponse<NamespaceBindingResponse>> bindNamespace(
            @PathVariable Long workspaceId,
            @Valid @RequestBody BindNamespaceRequest request) {

        var binding = bindNamespaceUseCase.bind(workspaceId, request.clusterId(), request.namespace());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(binding)));
    }

    @DeleteMapping("/{workspaceId}/namespaces/{bindingId}")
    public ResponseEntity<Void> unbindNamespace(
            @PathVariable Long workspaceId,
            @PathVariable Long bindingId) {

        bindNamespaceUseCase.unbind(bindingId);
        return ResponseEntity.noContent().build();
    }

    // --- Quota ---

    @GetMapping("/{workspaceId}/quota")
    public ResponseEntity<ApiResponse<WorkspaceQuotaResponse>> getQuota(
            @PathVariable Long workspaceId) {

        var quota = manageQuotaUseCase.getQuota(workspaceId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(quota)));
    }

    @PutMapping("/{workspaceId}/quota")
    public ResponseEntity<ApiResponse<WorkspaceQuotaResponse>> setQuota(
            @PathVariable Long workspaceId,
            @Valid @RequestBody SetQuotaRequest request) {

        var quota = new WorkspaceQuota(null, workspaceId,
                request.cpuLimit(), request.memoryLimit(), request.podLimit(),
                request.namespaceLimit(), request.storageLimit(),
                Instant.now(), Instant.now());
        var saved = manageQuotaUseCase.setQuota(workspaceId, quota);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(saved)));
    }
}
