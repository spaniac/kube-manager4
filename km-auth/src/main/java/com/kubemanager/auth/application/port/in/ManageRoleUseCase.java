package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleScope;

import java.util.List;

public interface ManageRoleUseCase {

    record CreateRoleCommand(
            String name,
            RoleScope scope,
            String displayName,
            String description,
            List<Permission> permissions
    ) {}

    record UpdateRoleCommand(
            String displayName,
            String description,
            List<Permission> permissions
    ) {}

    Role create(CreateRoleCommand command);

    Role update(Long roleId, UpdateRoleCommand command);

    void delete(Long roleId);

    Role getById(Long roleId);

    List<Role> listAll();
}
