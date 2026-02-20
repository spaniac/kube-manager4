package com.kubemanager.auth.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class RoleBindingChanged extends DomainEvent {

    private final Long userId;
    private final Long roleId;
    private final String action; // "BOUND" or "UNBOUND"

    public RoleBindingChanged(Long userId, Long roleId, String action) {
        super();
        this.userId = userId;
        this.roleId = roleId;
        this.action = action;
    }

    @Override
    public String getEventType() {
        return "ROLE_BINDING_CHANGED";
    }

    public Long getUserId() { return userId; }
    public Long getRoleId() { return roleId; }
    public String getAction() { return action; }
}
