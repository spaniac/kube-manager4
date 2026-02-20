package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;

public interface UpdateUserUseCase {

    record UpdateUserCommand(
            String email,
            String displayName,
            String avatarUrl,
            UserStatus status
    ) {}

    User update(Long userId, UpdateUserCommand command);
}
