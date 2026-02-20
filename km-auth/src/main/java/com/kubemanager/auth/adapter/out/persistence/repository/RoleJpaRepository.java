package com.kubemanager.auth.adapter.out.persistence.repository;

import com.kubemanager.auth.adapter.out.persistence.entity.RoleEntity;
import com.kubemanager.auth.domain.model.RoleScope;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleJpaRepository extends JpaRepository<RoleEntity, Long> {

    boolean existsByNameAndScope(String name, RoleScope scope);
}
