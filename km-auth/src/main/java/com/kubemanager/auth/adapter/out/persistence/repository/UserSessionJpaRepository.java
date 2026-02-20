package com.kubemanager.auth.adapter.out.persistence.repository;

import com.kubemanager.auth.adapter.out.persistence.entity.UserSessionEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserSessionJpaRepository extends JpaRepository<UserSessionEntity, Long> {

    @Query("""
            SELECT s FROM UserSessionEntity s
            WHERE s.refreshTokenHash = :hash
            AND s.revokedAt IS NULL
            AND s.expiresAt > CURRENT_TIMESTAMP
            """)
    Optional<UserSessionEntity> findActiveByRefreshTokenHash(@Param("hash") String hash);

    @Modifying
    @Query("UPDATE UserSessionEntity s SET s.revokedAt = CURRENT_TIMESTAMP WHERE s.refreshTokenHash = :hash AND s.revokedAt IS NULL")
    void revokeByRefreshTokenHash(@Param("hash") String hash);

    @Modifying
    @Query("UPDATE UserSessionEntity s SET s.revokedAt = CURRENT_TIMESTAMP WHERE s.userId = :userId AND s.revokedAt IS NULL")
    void revokeAllByUserId(@Param("userId") Long userId);
}
