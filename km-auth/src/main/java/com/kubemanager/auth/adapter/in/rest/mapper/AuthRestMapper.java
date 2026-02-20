package com.kubemanager.auth.adapter.in.rest.mapper;

import com.kubemanager.auth.adapter.in.rest.dto.CreateRoleRequest;
import com.kubemanager.auth.adapter.in.rest.dto.CreateUserRequest;
import com.kubemanager.auth.adapter.in.rest.dto.LoginResponse;
import com.kubemanager.auth.adapter.in.rest.dto.PermissionResponse;
import com.kubemanager.auth.adapter.in.rest.dto.RoleBindingResponse;
import com.kubemanager.auth.adapter.in.rest.dto.RoleResponse;
import com.kubemanager.auth.adapter.in.rest.dto.UserResponse;
import com.kubemanager.auth.application.port.in.CreateUserUseCase;
import com.kubemanager.auth.application.port.in.LoginUseCase;
import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.User;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthRestMapper {

    public LoginResponse toLoginResponse(LoginUseCase.LoginResult result) {
        var user = result.user();
        return new LoginResponse(
                result.accessToken(),
                result.refreshToken(),
                new LoginResponse.UserInfoResponse(
                        user.id(), user.username(), user.email(),
                        user.displayName(), user.roles()
                )
        );
    }

    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.id(),
                user.username(),
                user.email(),
                user.displayName(),
                user.avatarUrl(),
                user.status().name(),
                user.lastLoginAt(),
                user.createdAt(),
                user.updatedAt()
        );
    }

    public RoleResponse toRoleResponse(Role role) {
        var perms = role.permissions() != null
                ? role.permissions().stream()
                    .map(p -> new CreateRoleRequest.PermissionDto(p.resource(), p.actions()))
                    .toList()
                : List.<CreateRoleRequest.PermissionDto>of();
        return new RoleResponse(
                role.id(),
                role.name(),
                role.scope().name(),
                role.displayName(),
                role.description(),
                perms,
                role.builtIn(),
                role.createdAt(),
                role.updatedAt()
        );
    }

    public RoleBindingResponse toRoleBindingResponse(RoleBinding binding) {
        return new RoleBindingResponse(
                binding.id(),
                binding.userId(),
                binding.roleId(),
                binding.scopeType().name(),
                binding.scopeRef(),
                binding.createdAt()
        );
    }

    public PermissionResponse toPermissionResponse(Permission permission) {
        return new PermissionResponse(permission.resource(), permission.actions());
    }

    public List<CreateUserUseCase.RoleBindingInput> toRoleBindingInputs(
            List<CreateUserRequest.RoleBindingInput> inputs) {
        if (inputs == null) return null;
        return inputs.stream()
                .map(i -> new CreateUserUseCase.RoleBindingInput(i.roleId(), i.scopeType(), i.scopeRef()))
                .toList();
    }

    public List<Permission> toPermissionDomain(List<CreateRoleRequest.PermissionDto> dtos) {
        if (dtos == null) return List.of();
        return dtos.stream()
                .map(d -> new Permission(d.resource(), d.actions()))
                .toList();
    }
}
