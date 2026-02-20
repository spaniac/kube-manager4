package com.kubemanager.cluster.adapter.out.persistence.entity;

import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "clusters", schema = "km_cluster")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ClusterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClusterType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "connection_type", nullable = false, length = 20)
    private ClusterConnectionType connectionType;

    @Column(name = "kubeconfig_encrypted", nullable = false, columnDefinition = "TEXT")
    private String kubeconfigEncrypted;

    @Column(name = "api_server_url", length = 500)
    private String apiServerUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClusterStatus status;

    @Column(length = 50)
    private String version;

    @Column(name = "node_count", nullable = false)
    @Builder.Default
    private int nodeCount = 0;

    @Column(name = "last_heartbeat_at")
    private Instant lastHeartbeatAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Version
    @Column(name = "version_num", nullable = false)
    private int versionNum;

    @OneToMany(mappedBy = "cluster", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ClusterLabelEntity> labels = new ArrayList<>();

    public void addLabel(String key, String value) {
        var label = ClusterLabelEntity.builder()
                .cluster(this)
                .labelKey(key)
                .labelValue(value)
                .build();
        labels.add(label);
    }

    public void clearLabels() {
        labels.clear();
    }
}
