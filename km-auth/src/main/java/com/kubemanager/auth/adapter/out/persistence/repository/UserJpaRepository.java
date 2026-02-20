package com.kubemanager.auth.adapter.out.persistence.repository;

import com.kubemanager.auth.adapter.out.persistence.entity.UserEntity;
import com.kubemanager.auth.domain.model.UserStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsernameAndDeletedAtIsNull(String username);

    Optional<UserEntity> findByEmailAndDeletedAtIsNull(String email);

    Optional<UserEntity> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("""
            SELECT u FROM UserEntity u
            WHERE u.deletedAt IS NULL
            AND (:status IS NULL OR u.status = :status)
            AND (:search IS NULL OR :search = ''
                 OR LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
                 OR LOWER(u.displayName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<UserEntity> findAllWithFilters(
            @Param("search") String search,
            @Param("status") UserStatus status,
            Pageable pageable);
}
