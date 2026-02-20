package com.kubemanager.auth.application.port.out;

import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.PageResponse;

import java.util.Optional;

public interface UserPersistencePort {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    PageResponse<User> findAll(org.springframework.data.domain.Pageable pageable, String search, UserStatus status);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
