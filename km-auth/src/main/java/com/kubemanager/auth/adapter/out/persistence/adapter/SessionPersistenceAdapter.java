package com.kubemanager.auth.adapter.out.persistence.adapter;

import com.kubemanager.auth.adapter.out.persistence.entity.UserSessionEntity;
import com.kubemanager.auth.adapter.out.persistence.repository.UserSessionJpaRepository;
import com.kubemanager.auth.application.port.out.SessionPersistencePort;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SessionPersistenceAdapter implements SessionPersistencePort {

    private final UserSessionJpaRepository sessionRepository;

    @Override
    public void saveSession(Long userId, String refreshTokenHash, String ipAddress,
                            String userAgent, Instant expiresAt) {
        var entity = UserSessionEntity.builder()
                .userId(userId)
                .refreshTokenHash(refreshTokenHash)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .createdAt(Instant.now())
                .expiresAt(expiresAt)
                .build();
        sessionRepository.save(entity);
    }

    @Override
    public Optional<Long> findUserIdByRefreshTokenHash(String refreshTokenHash) {
        return sessionRepository.findActiveByRefreshTokenHash(refreshTokenHash)
                .map(UserSessionEntity::getUserId);
    }

    @Override
    public void revokeByRefreshTokenHash(String refreshTokenHash) {
        sessionRepository.revokeByRefreshTokenHash(refreshTokenHash);
    }

    @Override
    public void revokeAllByUserId(Long userId) {
        sessionRepository.revokeAllByUserId(userId);
    }
}
