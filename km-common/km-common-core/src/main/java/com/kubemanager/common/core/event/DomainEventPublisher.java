package com.kubemanager.common.core.event;

public interface DomainEventPublisher {

    void publish(DomainEvent event);
}
