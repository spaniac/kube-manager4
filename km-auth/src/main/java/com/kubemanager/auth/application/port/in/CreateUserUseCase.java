package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.User;

import java.util.List;

public interface CreateUserUseCase {

    record CreateUserCommand(
            String username,
            String email,
            String password,
            String displayName,
            List<RoleBindingInput> roleBindings
    ) {}

    record RoleBindingInput(Long roleId, String scopeType, String scopeRef) {}

    User create(CreateUserCommand command);
}
