package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.ChangePasswordUseCase;
import com.kubemanager.auth.application.port.in.CreateUserUseCase;
import com.kubemanager.auth.application.port.in.GetUserPermissionsUseCase;
import com.kubemanager.auth.application.port.in.GetUserUseCase;
import com.kubemanager.auth.application.port.in.ListUsersUseCase;
import com.kubemanager.auth.application.port.in.UpdateUserUseCase;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.event.UserCreated;
import com.kubemanager.auth.domain.event.UserUpdated;
import com.kubemanager.auth.domain.exception.AuthErrorCode;
import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.core.exception.CommonErrorCode;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements CreateUserUseCase, GetUserUseCase, ListUsersUseCase,
        UpdateUserUseCase, ChangePasswordUseCase, GetUserPermissionsUseCase {

    private final UserPersistencePort userPersistence;
    private final RolePersistencePort rolePersistence;
    private final AuthEventPort eventPort;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User create(CreateUserCommand command) {
        if (userPersistence.existsByUsername(command.username())) {
            throw new KmException(AuthErrorCode.USERNAME_DUPLICATE);
        }
        if (userPersistence.existsByEmail(command.email())) {
            throw new KmException(AuthErrorCode.EMAIL_DUPLICATE);
        }

        var now = Instant.now();
        var user = new User(
                null,
                command.username(),
                command.email(),
                passwordEncoder.encode(command.password()),
                command.displayName(),
                null,
                UserStatus.ACTIVE,
                null,
                now,
                0,
                null,
                now,
                now,
                null
        );

        User saved = userPersistence.save(user);

        if (command.roleBindings() != null) {
            for (var rb : command.roleBindings()) {
                var binding = new com.kubemanager.auth.domain.model.RoleBinding(
                        null, saved.id(), rb.roleId(),
                        RoleScope.valueOf(rb.scopeType()), rb.scopeRef(), now
                );
                rolePersistence.saveBinding(binding);
            }
        }

        eventPort.publish(new UserCreated(saved.id(), saved.username()));
        log.info("User created: id={}, username={}", saved.id(), saved.username());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public User getById(Long userId) {
        return userPersistence.findById(userId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public User getByUsername(String username) {
        return userPersistence.findByUsername(username)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<User> list(PageRequest pageRequest, UserStatus status) {
        return userPersistence.findAll(pageRequest.toSpringPageable(), pageRequest.search(), status);
    }

    @Override
    public User update(Long userId, UpdateUserCommand command) {
        var existing = userPersistence.findById(userId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        if (command.email() != null && !command.email().equals(existing.email())) {
            if (userPersistence.existsByEmail(command.email())) {
                throw new KmException(AuthErrorCode.EMAIL_DUPLICATE);
            }
        }

        var updated = new User(
                existing.id(),
                existing.username(),
                command.email() != null ? command.email() : existing.email(),
                existing.passwordHash(),
                command.displayName() != null ? command.displayName() : existing.displayName(),
                command.avatarUrl() != null ? command.avatarUrl() : existing.avatarUrl(),
                command.status() != null ? command.status() : existing.status(),
                existing.lastLoginAt(),
                existing.passwordChangedAt(),
                existing.failedLoginCount(),
                existing.lockedUntil(),
                existing.createdAt(),
                Instant.now(),
                command.status() == UserStatus.INACTIVE ? Instant.now() : existing.deletedAt()
        );

        User saved = userPersistence.save(updated);
        eventPort.publish(new UserUpdated(saved.id(), saved.username()));
        return saved;
    }

    @Override
    public void changePassword(ChangePasswordCommand command) {
        var user = userPersistence.findById(command.userId())
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        if (!passwordEncoder.matches(command.currentPassword(), user.passwordHash())) {
            throw new KmException(AuthErrorCode.INVALID_CREDENTIALS);
        }

        if (command.newPassword().length() < 8) {
            throw new KmException(AuthErrorCode.PASSWORD_POLICY_VIOLATION);
        }

        var updated = new User(
                user.id(), user.username(), user.email(),
                passwordEncoder.encode(command.newPassword()),
                user.displayName(), user.avatarUrl(), user.status(),
                user.lastLoginAt(), Instant.now(), user.failedLoginCount(),
                user.lockedUntil(), user.createdAt(), Instant.now(), user.deletedAt()
        );

        userPersistence.save(updated);
        log.info("Password changed: userId={}", command.userId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> getPermissions(Long userId) {
        userPersistence.findById(userId)
                .orElseThrow(() -> new KmException(CommonErrorCode.NOT_FOUND));

        return rolePersistence.findBindingsByUserId(userId).stream()
                .flatMap(rb -> rolePersistence.findById(rb.roleId()).stream())
                .flatMap(role -> role.permissions().stream())
                .distinct()
                .toList();
    }
}
