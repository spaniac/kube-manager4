package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.BindRoleUseCase;
import com.kubemanager.auth.application.port.in.ManageRoleUseCase;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.event.RoleBindingChanged;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.common.core.exception.CommonErrorCode;
import com.kubemanager.common.core.exception.KmException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoleService implements ManageRoleUseCase, BindRoleUseCase {

    private final RolePersistencePort rolePersistence;
    private final UserPersistencePort userPersistence;
    private final AuthEventPort eventPort;

    @Override
    public Role create(CreateRoleCommand command) {
        if (rolePersistence.existsByNameAndScope(command.name(), command.scope())) {
            throw new KmException(CommonErrorCode.CONFLICT);
        }

        var role = new Role(
                null,
                command.name(),
                command.scope(),
                command.displayName(),
                command.description(),
                command.permissions(),
                false,
                Instant.now(),
                Instant.now()
        );

        Role saved = rolePersistence.save(role);
        log.info("Role created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    public Role update(Long roleId, UpdateRoleCommand command) {
        var existing = rolePersistence.findById(roleId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        var updated = new Role(
                existing.id(),
                existing.name(),
                existing.scope(),
                command.displayName() != null ? command.displayName() : existing.displayName(),
                command.description() != null ? command.description() : existing.description(),
                command.permissions() != null ? command.permissions() : existing.permissions(),
                existing.builtIn(),
                existing.createdAt(),
                Instant.now()
        );

        return rolePersistence.save(updated);
    }

    @Override
    public void delete(Long roleId) {
        var role = rolePersistence.findById(roleId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        if (role.builtIn()) {
            throw new KmException(CommonErrorCode.FORBIDDEN);
        }

        rolePersistence.deleteById(roleId);
        log.info("Role deleted: id={}, name={}", role.id(), role.name());
    }

    @Override
    @Transactional(readOnly = true)
    public Role getById(Long roleId) {
        return rolePersistence.findById(roleId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> listAll() {
        return rolePersistence.findAll();
    }

    @Override
    public RoleBinding bind(BindRoleCommand command) {
        userPersistence.findById(command.userId())
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));
        rolePersistence.findById(command.roleId())
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        var binding = new RoleBinding(
                null,
                command.userId(),
                command.roleId(),
                command.scopeType(),
                command.scopeRef(),
                Instant.now()
        );

        RoleBinding saved = rolePersistence.saveBinding(binding);
        eventPort.publish(new RoleBindingChanged(command.userId(), command.roleId(), "BOUND"));
        log.info("Role bound: userId={}, roleId={}", command.userId(), command.roleId());
        return saved;
    }

    @Override
    public void unbind(Long bindingId) {
        var binding = rolePersistence.findBindingById(bindingId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        rolePersistence.deleteBindingById(bindingId);
        eventPort.publish(new RoleBindingChanged(binding.userId(), binding.roleId(), "UNBOUND"));
        log.info("Role unbound: bindingId={}", bindingId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleBinding> list(Long userId, RoleScope scopeType, String scopeRef) {
        return rolePersistence.findBindings(userId, scopeType, scopeRef);
    }
}
