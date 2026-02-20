package com.kubemanager.auth.adapter.out.persistence.entity;

import com.kubemanager.auth.domain.model.RoleScope;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "role_bindings", schema = "km_auth")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleBindingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "role_id", nullable = false)
    private Long roleId;

    @Enumerated(EnumType.STRING)
    @Column(name = "scope_type", nullable = false, length = 20)
    private RoleScope scopeType;

    @Column(name = "scope_ref", length = 255)
    private String scopeRef;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
