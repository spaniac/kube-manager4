package com.kubemanager.notification.adapter.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationHistoryRepository extends JpaRepository<NotificationHistoryEntity, Long> {

    @Query("""
            SELECT h FROM NotificationHistoryEntity h
            WHERE (:eventType IS NULL OR h.eventType = :eventType)
            AND (:status IS NULL OR CAST(h.status AS string) = :status)
            ORDER BY h.createdAt DESC
            """)
    Page<NotificationHistoryEntity> search(
            Pageable pageable,
            @Param("eventType") String eventType,
            @Param("status") String status
    );
}
