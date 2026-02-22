package com.kubemanager.monitor.adapter.out.persistence.entity;

import com.kubemanager.monitor.domain.model.PanelType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "dashboard_panels", schema = "km_monitor")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DashboardPanelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dashboard_id", nullable = false)
    private DashboardEntity dashboard;

    @Column(name = "panel_key", nullable = false, length = 50)
    private String panelKey;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "panel_type", nullable = false, length = 30)
    private PanelType panelType;

    @Column(name = "promql_query", nullable = false, columnDefinition = "TEXT")
    private String promqlQuery;

    @Column(name = "position_x", nullable = false)
    @Builder.Default
    private int positionX = 0;

    @Column(name = "position_y", nullable = false)
    @Builder.Default
    private int positionY = 0;

    @Column(nullable = false)
    @Builder.Default
    private int width = 6;

    @Column(nullable = false)
    @Builder.Default
    private int height = 4;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> options = Map.of();

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private int sortOrder = 0;
}
