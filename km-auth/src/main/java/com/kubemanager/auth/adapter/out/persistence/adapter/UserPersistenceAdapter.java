package com.kubemanager.auth.adapter.out.persistence.adapter;

import com.kubemanager.auth.adapter.out.persistence.repository.UserJpaRepository;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.PageResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserPersistencePort {

    private final UserJpaRepository userRepository;
    private final PersistenceMapper mapper;

    @Override
    public User save(User user) {
        var entity = mapper.toEntity(user);
        var saved = userRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findByIdAndDeletedAtIsNull(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameAndDeletedAtIsNull(username)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailAndDeletedAtIsNull(email)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<User> findAll(Pageable pageable, String search, UserStatus status) {
        var page = userRepository.findAllWithFilters(search, status, pageable);
        var domainPage = page.map(mapper::toDomain);
        return PageResponse.from(domainPage);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
