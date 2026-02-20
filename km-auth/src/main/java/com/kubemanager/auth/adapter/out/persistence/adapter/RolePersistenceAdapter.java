package com.kubemanager.auth.adapter.out.persistence.adapter;

import com.kubemanager.auth.adapter.out.persistence.repository.RoleBindingJpaRepository;
import com.kubemanager.auth.adapter.out.persistence.repository.RoleJpaRepository;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RolePersistenceAdapter implements RolePersistencePort {

    private final RoleJpaRepository roleRepository;
    private final RoleBindingJpaRepository bindingRepository;
    private final PersistenceMapper mapper;

    @Override
    public Role save(Role role) {
        var entity = mapper.toEntity(role);
        var saved = roleRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Role> findById(Long id) {
        return roleRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByNameAndScope(String name, RoleScope scope) {
        return roleRepository.existsByNameAndScope(name, scope);
    }

    @Override
    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    public RoleBinding saveBinding(RoleBinding binding) {
        var entity = mapper.toEntity(binding);
        var saved = bindingRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<RoleBinding> findBindingById(Long id) {
        return bindingRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<RoleBinding> findBindings(Long userId, RoleScope scopeType, String scopeRef) {
        return bindingRepository.findWithFilters(userId, scopeType, scopeRef).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<RoleBinding> findBindingsByUserId(Long userId) {
        return bindingRepository.findByUserId(userId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteBindingById(Long id) {
        bindingRepository.deleteById(id);
    }
}
