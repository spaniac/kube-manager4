package com.kubemanager.workspace.adapter.out.persistence.entity;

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

import java.time.Instant;

@Entity
@Table(name = "namespace_bindings", schema = "km_workspace")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class NamespaceBindingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workspace_id", nullable = false)
    private Long workspaceId;

    @Column(name = "cluster_id", nullable = false)
    private Long clusterId;

    @Column(nullable = false, length = 253)
    private String namespace;

    @Column(name = "is_managed", nullable = false)
    @Builder.Default
    private boolean isManaged = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
