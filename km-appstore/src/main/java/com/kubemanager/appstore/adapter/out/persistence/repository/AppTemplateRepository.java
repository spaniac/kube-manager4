package com.kubemanager.appstore.adapter.out.persistence.repository;

import com.kubemanager.appstore.adapter.out.persistence.entity.AppTemplateEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppTemplateRepository extends JpaRepository<AppTemplateEntity, Long> {

    @Query("SELECT t FROM AppTemplateEntity t WHERE " +
           "(:category IS NULL OR t.category = :category) AND " +
           "(:repoId IS NULL OR t.chartRepoId = :repoId) AND " +
           "(:search IS NULL OR :search = '' OR LOWER(t.chartName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(t.displayName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppTemplateEntity> findAllFiltered(
            @Param("category") String category,
            @Param("repoId") Long repoId,
            @Param("search") String search,
            Pageable pageable);

    boolean existsByChartRepoIdAndChartName(Long chartRepoId, String chartName);
}
