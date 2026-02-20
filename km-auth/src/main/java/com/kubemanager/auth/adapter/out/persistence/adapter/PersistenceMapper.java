package com.kubemanager.auth.adapter.out.persistence.adapter;

import com.kubemanager.auth.adapter.out.persistence.entity.RoleBindingEntity;
import com.kubemanager.auth.adapter.out.persistence.entity.RoleEntity;
import com.kubemanager.auth.adapter.out.persistence.entity.UserEntity;
import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.common.core.util.JsonUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class PersistenceMapper {

    private static final ObjectMapper MAPPER = JsonUtils.getMapper();
    private static final TypeReference<List<Permission>> PERM_TYPE = new TypeReference<>() {};

    public User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getDisplayName(),
                entity.getAvatarUrl(),
                entity.getStatus(),
                entity.getLastLoginAt(),
                entity.getPasswordChangedAt(),
                entity.getFailedLoginCount(),
                entity.getLockedUntil(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    public UserEntity toEntity(User domain) {
        return UserEntity.builder()
                .id(domain.id())
                .username(domain.username())
                .email(domain.email())
                .passwordHash(domain.passwordHash())
                .displayName(domain.displayName())
                .avatarUrl(domain.avatarUrl())
                .status(domain.status())
                .lastLoginAt(domain.lastLoginAt())
                .passwordChangedAt(domain.passwordChangedAt())
                .failedLoginCount(domain.failedLoginCount())
                .lockedUntil(domain.lockedUntil())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .deletedAt(domain.deletedAt())
                .build();
    }

    public Role toDomain(RoleEntity entity) {
        List<Permission> perms = parsePermissions(entity.getPermissions());
        return new Role(
                entity.getId(),
                entity.getName(),
                entity.getScope(),
                entity.getDisplayName(),
                entity.getDescription(),
                perms,
                entity.isBuiltIn(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public RoleEntity toEntity(Role domain) {
        return RoleEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .scope(domain.scope())
                .displayName(domain.displayName())
                .description(domain.description())
                .permissions(JsonUtils.toJson(domain.permissions()))
                .builtIn(domain.builtIn())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    public RoleBinding toDomain(RoleBindingEntity entity) {
        return new RoleBinding(
                entity.getId(),
                entity.getUserId(),
                entity.getRoleId(),
                entity.getScopeType(),
                entity.getScopeRef(),
                entity.getCreatedAt()
        );
    }

    public RoleBindingEntity toEntity(RoleBinding domain) {
        return RoleBindingEntity.builder()
                .id(domain.id())
                .userId(domain.userId())
                .roleId(domain.roleId())
                .scopeType(domain.scopeType())
                .scopeRef(domain.scopeRef())
                .createdAt(domain.createdAt())
                .build();
    }

    private List<Permission> parsePermissions(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return MAPPER.readValue(json, PERM_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to parse permissions JSON", e);
        }
    }
}
