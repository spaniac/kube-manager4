package com.kubemanager.auth.application.port.out;

import java.time.Instant;
import java.util.Optional;

public interface SessionPersistencePort {

    void saveSession(Long userId, String refreshTokenHash, String ipAddress,
                     String userAgent, Instant expiresAt);

    Optional<Long> findUserIdByRefreshTokenHash(String refreshTokenHash);

    void revokeByRefreshTokenHash(String refreshTokenHash);

    void revokeAllByUserId(Long userId);
}
