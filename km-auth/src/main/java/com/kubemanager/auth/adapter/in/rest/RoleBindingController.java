package com.kubemanager.auth.adapter.in.rest;

import com.kubemanager.auth.adapter.in.rest.dto.CreateRoleBindingRequest;
import com.kubemanager.auth.adapter.in.rest.dto.RoleBindingResponse;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.BindRoleUseCase;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/role-bindings")
@RequiredArgsConstructor
public class RoleBindingController {

    private final BindRoleUseCase bindRoleUseCase;
    private final AuthRestMapper mapper;

    @GetMapping
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<List<RoleBindingResponse>> listBindings(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String scopeType,
            @RequestParam(required = false) String scopeRef) {
        RoleScope scope = scopeType != null ? RoleScope.valueOf(scopeType) : null;
        var bindings = bindRoleUseCase.list(userId, scope, scopeRef);
        var response = bindings.stream()
                .map(mapper::toRoleBindingResponse)
                .toList();
        return ApiResponse.of(response);
    }

    @PostMapping
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<RoleBindingResponse> createBinding(
            @Valid @RequestBody CreateRoleBindingRequest request) {
        var command = new BindRoleUseCase.BindRoleCommand(
                request.userId(),
                request.roleId(),
                RoleScope.valueOf(request.scopeType()),
                request.scopeRef()
        );
        var binding = bindRoleUseCase.bind(command);
        return ApiResponse.of(mapper.toRoleBindingResponse(binding));
    }

    @DeleteMapping("/{bindingId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<Void> deleteBinding(@PathVariable Long bindingId) {
        bindRoleUseCase.unbind(bindingId);
        return ApiResponse.of(null);
    }
}
