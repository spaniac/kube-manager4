package com.kubemanager.auth.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class UserCreated extends DomainEvent {

    private final Long userId;
    private final String username;

    public UserCreated(Long userId, String username) {
        super();
        this.userId = userId;
        this.username = username;
    }

    @Override
    public String getEventType() {
        return "USER_CREATED";
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
}
