package com.kubemanager.workspace.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface WorkspaceEventPort {

    void publish(DomainEvent event);
}
