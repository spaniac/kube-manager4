package com.kubemanager.edge.adapter.in.rest.dto;

public record CloudStreamStatusResponse(
        boolean connected,
        String cloudCoreAddress,
        int connectedNodes,
        int totalNodes
) {}
