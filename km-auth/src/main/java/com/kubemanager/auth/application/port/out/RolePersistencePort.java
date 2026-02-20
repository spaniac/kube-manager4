package com.kubemanager.auth.application.port.out;

import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;

import java.util.List;
import java.util.Optional;

public interface RolePersistencePort {

    Role save(Role role);

    Optional<Role> findById(Long id);

    List<Role> findAll();

    boolean existsByNameAndScope(String name, RoleScope scope);

    void deleteById(Long id);

    // Role Bindings
    RoleBinding saveBinding(RoleBinding binding);

    Optional<RoleBinding> findBindingById(Long id);

    List<RoleBinding> findBindings(Long userId, RoleScope scopeType, String scopeRef);

    List<RoleBinding> findBindingsByUserId(Long userId);

    void deleteBindingById(Long id);
}
