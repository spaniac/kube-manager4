package com.kubemanager.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateUserRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 100) String password,
        @Size(max = 100) String displayName,
        List<RoleBindingInput> roleBindings
) {
    public record RoleBindingInput(Long roleId, String scopeType, String scopeRef) {}
}
