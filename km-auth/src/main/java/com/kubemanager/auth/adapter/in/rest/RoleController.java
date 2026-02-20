package com.kubemanager.auth.adapter.in.rest;

import com.kubemanager.auth.adapter.in.rest.dto.CreateRoleRequest;
import com.kubemanager.auth.adapter.in.rest.dto.RoleResponse;
import com.kubemanager.auth.adapter.in.rest.dto.UpdateRoleRequest;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.ManageRoleUseCase;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.security.rbac.PlatformRole;
import com.kubemanager.common.security.rbac.RequireRole;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final ManageRoleUseCase manageRoleUseCase;
    private final AuthRestMapper mapper;

    @GetMapping
    public ApiResponse<List<RoleResponse>> listRoles() {
        var roles = manageRoleUseCase.listAll();
        var response = roles.stream()
                .map(mapper::toRoleResponse)
                .toList();
        return ApiResponse.of(response);
    }

    @PostMapping
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        var command = new ManageRoleUseCase.CreateRoleCommand(
                request.name(),
                RoleScope.valueOf(request.scope()),
                request.displayName(),
                request.description(),
                mapper.toPermissionDomain(request.permissions())
        );
        var role = manageRoleUseCase.create(command);
        return ApiResponse.of(mapper.toRoleResponse(role));
    }

    @GetMapping("/{roleId}")
    public ApiResponse<RoleResponse> getRole(@PathVariable Long roleId) {
        var role = manageRoleUseCase.getById(roleId);
        return ApiResponse.of(mapper.toRoleResponse(role));
    }

    @PutMapping("/{roleId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<RoleResponse> updateRole(
            @PathVariable Long roleId,
            @Valid @RequestBody UpdateRoleRequest request) {
        var command = new ManageRoleUseCase.UpdateRoleCommand(
                request.displayName(),
                request.description(),
                mapper.toPermissionDomain(request.permissions())
        );
        var role = manageRoleUseCase.update(roleId, command);
        return ApiResponse.of(mapper.toRoleResponse(role));
    }

    @DeleteMapping("/{roleId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<Void> deleteRole(@PathVariable Long roleId) {
        manageRoleUseCase.delete(roleId);
        return ApiResponse.of(null);
    }
}
