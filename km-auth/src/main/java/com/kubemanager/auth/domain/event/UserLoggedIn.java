package com.kubemanager.auth.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class UserLoggedIn extends DomainEvent {

    private final Long userId;
    private final String username;
    private final String ipAddress;

    public UserLoggedIn(Long userId, String username, String ipAddress) {
        super();
        this.userId = userId;
        this.username = username;
        this.ipAddress = ipAddress;
    }

    @Override
    public String getEventType() {
        return "USER_LOGGED_IN";
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getIpAddress() { return ipAddress; }
}
