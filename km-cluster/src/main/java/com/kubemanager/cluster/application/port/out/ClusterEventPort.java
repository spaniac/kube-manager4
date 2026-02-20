package com.kubemanager.cluster.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface ClusterEventPort {

    void publish(DomainEvent event);
}
