package com.kubemanager.auth.application.port.in;

import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

public interface ListUsersUseCase {

    PageResponse<User> list(PageRequest pageRequest, UserStatus status);
}
