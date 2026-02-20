package com.kubemanager.auth.adapter.in.rest;

import com.kubemanager.auth.adapter.in.rest.dto.ChangePasswordRequest;
import com.kubemanager.auth.adapter.in.rest.dto.CreateUserRequest;
import com.kubemanager.auth.adapter.in.rest.dto.PermissionResponse;
import com.kubemanager.auth.adapter.in.rest.dto.UpdateMyProfileRequest;
import com.kubemanager.auth.adapter.in.rest.dto.UpdateUserRequest;
import com.kubemanager.auth.adapter.in.rest.dto.UserResponse;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.ChangePasswordUseCase;
import com.kubemanager.auth.application.port.in.CreateUserUseCase;
import com.kubemanager.auth.application.port.in.GetUserPermissionsUseCase;
import com.kubemanager.auth.application.port.in.GetUserUseCase;
import com.kubemanager.auth.application.port.in.ListUsersUseCase;
import com.kubemanager.auth.application.port.in.UpdateUserUseCase;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.security.context.SecurityContextHolder;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUserUseCase getUserUseCase;
    private final ListUsersUseCase listUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final GetUserPermissionsUseCase getUserPermissionsUseCase;
    private final AuthRestMapper mapper;

    @GetMapping
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<PageResponse<UserResponse>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        var pageRequest = new PageRequest(page, size, sort, search);
        UserStatus userStatus = status != null ? UserStatus.valueOf(status) : null;
        var result = listUsersUseCase.list(pageRequest, userStatus);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toUserResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ApiResponse.ofPage(mapped);
    }

    @PostMapping
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        var command = new CreateUserUseCase.CreateUserCommand(
                request.username(),
                request.email(),
                request.password(),
                request.displayName(),
                mapper.toRoleBindingInputs(request.roleBindings())
        );
        var user = createUserUseCase.create(command);
        return ApiResponse.of(mapper.toUserResponse(user));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> getMe() {
        var principal = SecurityContextHolder.current();
        var user = getUserUseCase.getById(Long.parseLong(principal.userId()));
        return ApiResponse.of(mapper.toUserResponse(user));
    }

    @PutMapping("/me")
    public ApiResponse<UserResponse> updateMe(@Valid @RequestBody UpdateMyProfileRequest request) {
        var principal = SecurityContextHolder.current();
        Long userId = Long.parseLong(principal.userId());
        var command = new UpdateUserUseCase.UpdateUserCommand(
                request.email(), request.displayName(), null, null
        );
        var user = updateUserUseCase.update(userId, command);
        return ApiResponse.of(mapper.toUserResponse(user));
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request) {
        var principal = SecurityContextHolder.current();
        Long userId = Long.parseLong(principal.userId());
        var command = new ChangePasswordUseCase.ChangePasswordCommand(
                userId, request.currentPassword(), request.newPassword()
        );
        changePasswordUseCase.changePassword(command);
        return ApiResponse.of(null);
    }

    @GetMapping("/{userId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<UserResponse> getUser(@PathVariable Long userId) {
        var user = getUserUseCase.getById(userId);
        return ApiResponse.of(mapper.toUserResponse(user));
    }

    @PutMapping("/{userId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<UserResponse> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        UserStatus userStatus = request.status() != null ? UserStatus.valueOf(request.status()) : null;
        var command = new UpdateUserUseCase.UpdateUserCommand(
                request.email(), request.displayName(), request.avatarUrl(), userStatus
        );
        var user = updateUserUseCase.update(userId, command);
        return ApiResponse.of(mapper.toUserResponse(user));
    }

    @DeleteMapping("/{userId}")
    @RequireRole(PlatformRole.PLATFORM_ADMIN)
    public ApiResponse<Void> deleteUser(@PathVariable Long userId) {
        var command = new UpdateUserUseCase.UpdateUserCommand(
                null, null, null, UserStatus.INACTIVE
        );
        updateUserUseCase.update(userId, command);
        return ApiResponse.of(null);
    }

    @GetMapping("/{userId}/permissions")
    public ApiResponse<List<PermissionResponse>> getUserPermissions(@PathVariable Long userId) {
        var permissions = getUserPermissionsUseCase.getPermissions(userId);
        var response = permissions.stream()
                .map(mapper::toPermissionResponse)
                .toList();
        return ApiResponse.of(response);
    }
}
