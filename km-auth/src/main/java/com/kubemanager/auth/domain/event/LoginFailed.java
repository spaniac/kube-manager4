package com.kubemanager.auth.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class LoginFailed extends DomainEvent {

    private final String username;
    private final String ipAddress;
    private final String reason;

    public LoginFailed(String username, String ipAddress, String reason) {
        super();
        this.username = username;
        this.ipAddress = ipAddress;
        this.reason = reason;
    }

    @Override
    public String getEventType() {
        return "LOGIN_FAILED";
    }

    public String getUsername() { return username; }
    public String getIpAddress() { return ipAddress; }
    public String getReason() { return reason; }
}
