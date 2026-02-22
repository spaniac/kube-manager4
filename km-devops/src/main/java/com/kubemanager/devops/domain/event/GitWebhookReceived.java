package com.kubemanager.devops.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class GitWebhookReceived extends DomainEvent {

    private final String provider;
    private final String repositoryUrl;
    private final String branch;
    private final String eventType;

    public GitWebhookReceived(String provider, String repositoryUrl, String branch, String eventType) {
        super();
        this.provider = provider;
        this.repositoryUrl = repositoryUrl;
        this.branch = branch;
        this.eventType = eventType;
    }

    @Override
    public String getEventType() {
        return "GitWebhookReceived";
    }

    public String getProvider() { return provider; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getBranch() { return branch; }
    public String getWebhookEventType() { return eventType; }
}
