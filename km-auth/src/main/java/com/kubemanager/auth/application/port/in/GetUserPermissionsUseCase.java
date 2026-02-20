package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.Permission;

import java.util.List;

public interface GetUserPermissionsUseCase {

    List<Permission> getPermissions(Long userId);
}
