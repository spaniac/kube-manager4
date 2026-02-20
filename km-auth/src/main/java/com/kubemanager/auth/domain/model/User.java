package com.kubemanager.auth.domain.model;

import java.time.Instant;

public record User(
        Long id,
        String username,
        String email,
        String passwordHash,
        String displayName,
        String avatarUrl,
        UserStatus status,
        Instant lastLoginAt,
        Instant passwordChangedAt,
        int failedLoginCount,
        Instant lockedUntil,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {

    public boolean isActive() {
        return status == UserStatus.ACTIVE && deletedAt == null;
    }

    public boolean isLocked() {
        return status == UserStatus.LOCKED
                || (lockedUntil != null && lockedUntil.isAfter(Instant.now()));
    }

    public User withFailedLogin() {
        int newCount = failedLoginCount + 1;
        UserStatus newStatus = newCount >= 5 ? UserStatus.LOCKED : status;
        Instant newLockedUntil = newCount >= 5 ? Instant.now().plusSeconds(1800) : lockedUntil;
        return new User(id, username, email, passwordHash, displayName, avatarUrl,
                newStatus, lastLoginAt, passwordChangedAt, newCount, newLockedUntil,
                createdAt, updatedAt, deletedAt);
    }

    public User withLoginSuccess() {
        return new User(id, username, email, passwordHash, displayName, avatarUrl,
                status, Instant.now(), passwordChangedAt, 0, null,
                createdAt, updatedAt, deletedAt);
    }
}
