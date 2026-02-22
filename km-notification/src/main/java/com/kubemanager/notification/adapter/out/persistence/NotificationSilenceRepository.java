package com.kubemanager.notification.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface NotificationSilenceRepository extends JpaRepository<NotificationSilenceEntity, Long> {

    @Query("""
            SELECT s FROM NotificationSilenceEntity s
            WHERE s.userId = :userId
            AND s.startsAt <= :now
            AND s.endsAt > :now
            """)
    List<NotificationSilenceEntity> findActiveSilences(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );
}
