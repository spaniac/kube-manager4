package com.kubemanager.logging.adapter.out.persistence.repository;

import com.kubemanager.logging.adapter.out.persistence.entity.AuditLogEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogEntity, Long>,
        JpaSpecificationExecutor<AuditLogEntity> {

    @Query(value = """
            SELECT date_trunc(:interval, a.created_at) AS bucket,
                   COUNT(*) AS cnt
            FROM km_logging.audit_logs a
            WHERE a.created_at >= :startTime
              AND a.created_at <= :endTime
            GROUP BY bucket
            ORDER BY bucket
            """, nativeQuery = true)
    java.util.List<Object[]> countByInterval(
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime,
            @Param("interval") String interval
    );
}
