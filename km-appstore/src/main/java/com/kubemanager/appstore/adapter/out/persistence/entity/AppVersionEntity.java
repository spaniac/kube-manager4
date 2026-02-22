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
@Table(name = "app_versions", schema = "km_appstore")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AppVersionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "chart_version", nullable = false, length = 50)
    private String chartVersion;

    @Column(name = "app_version", length = 50)
    private String appVersion;

    @Column(columnDefinition = "TEXT")
    private String readme;

    @Column(name = "values_yaml", columnDefinition = "TEXT")
    private String valuesYaml;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "values_schema", columnDefinition = "jsonb")
    private String valuesSchema;

    @Column(name = "chart_url", nullable = false, length = 500)
    private String chartUrl;

    @Column(length = 128)
    private String digest;

    @Column(name = "is_latest", nullable = false)
    @Builder.Default
    private boolean isLatest = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
