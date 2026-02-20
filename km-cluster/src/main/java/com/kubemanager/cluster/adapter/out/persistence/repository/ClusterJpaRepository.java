package com.kubemanager.cluster.adapter.out.persistence.repository;

import com.kubemanager.cluster.adapter.out.persistence.entity.ClusterEntity;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClusterJpaRepository extends JpaRepository<ClusterEntity, Long> {

    @Query("SELECT c FROM ClusterEntity c LEFT JOIN FETCH c.labels WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<ClusterEntity> findActiveById(@Param("id") Long id);

    boolean existsByNameAndDeletedAtIsNull(String name);

    @Query("SELECT c FROM ClusterEntity c WHERE c.deletedAt IS NULL")
    List<ClusterEntity> findAllActive();

    @Modifying
    @Query("UPDATE ClusterEntity c SET c.deletedAt = CURRENT_TIMESTAMP WHERE c.id = :id")
    void softDelete(@Param("id") Long id);

    @Query("""
            SELECT c FROM ClusterEntity c LEFT JOIN FETCH c.labels
            WHERE c.deletedAt IS NULL
            AND (:status IS NULL OR c.status = :status)
            AND (:type IS NULL OR c.type = :type)
            AND (:search IS NULL OR c.name LIKE %:search% OR c.displayName LIKE %:search%)
            """)
    Page<ClusterEntity> findAllWithFilters(
            @Param("status") ClusterStatus status,
            @Param("type") ClusterType type,
            @Param("search") String search,
            Pageable pageable);

    @Query("""
            SELECT c FROM ClusterEntity c LEFT JOIN FETCH c.labels
            JOIN c.labels l
            WHERE c.deletedAt IS NULL
            AND (:status IS NULL OR c.status = :status)
            AND (:type IS NULL OR c.type = :type)
            AND (:search IS NULL OR c.name LIKE %:search% OR c.displayName LIKE %:search%)
            AND l.labelKey = :labelKey AND l.labelValue = :labelValue
            """)
    Page<ClusterEntity> findAllWithFiltersAndLabel(
            @Param("status") ClusterStatus status,
            @Param("type") ClusterType type,
            @Param("search") String search,
            @Param("labelKey") String labelKey,
            @Param("labelValue") String labelValue,
            Pageable pageable);

    @Query("SELECT c.status, COUNT(c) FROM ClusterEntity c WHERE c.deletedAt IS NULL GROUP BY c.status")
    List<Object[]> countByStatusGrouped();

    @Query("SELECT COALESCE(SUM(c.nodeCount), 0) FROM ClusterEntity c WHERE c.deletedAt IS NULL")
    long sumNodeCount();
}
