package com.kubemanager.auth.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class UserUpdated extends DomainEvent {

    private final Long userId;
    private final String username;

    public UserUpdated(Long userId, String username) {
        super();
        this.userId = userId;
        this.username = username;
    }

    @Override
    public String getEventType() {
        return "USER_UPDATED";
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
}
