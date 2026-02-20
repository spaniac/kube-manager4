package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;

import java.util.List;

public interface BindRoleUseCase {

    record BindRoleCommand(Long userId, Long roleId, RoleScope scopeType, String scopeRef) {}

    RoleBinding bind(BindRoleCommand command);

    void unbind(Long bindingId);

    List<RoleBinding> list(Long userId, RoleScope scopeType, String scopeRef);
}
