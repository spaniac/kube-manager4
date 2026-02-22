package com.kubemanager.appstore.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "app_releases", schema = "km_appstore")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppReleaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "release_name", nullable = false, length = 253)
    private String releaseName;

    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "chart_name", nullable = false, length = 100)
    private String chartName;

    @Column(name = "chart_version", nullable = false, length = 50)
    private String chartVersion;

    @Column(name = "app_version", length = 50)
    private String appVersion;

    @Column(name = "cluster_id", nullable = false)
    private Long clusterId;

    @Column(nullable = false, length = 253)
    private String namespace;

    @Column(name = "workspace_id")
    private Long workspaceId;

    @Column(nullable = false, length = 30)
    private String status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "values_override", columnDefinition = "jsonb")
    @Builder.Default
    private String valuesOverride = "{}";

    @Column(nullable = false)
    @Builder.Default
    private int revision = 1;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "installed_by", nullable = false)
    private Long installedBy;

    @Column(name = "installed_at", nullable = false, updatable = false)
    private Instant installedAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
