package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.User;

public interface GetUserUseCase {

    User getById(Long userId);

    User getByUsername(String username);
}
