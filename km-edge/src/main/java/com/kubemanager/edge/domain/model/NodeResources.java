package com.kubemanager.edge.domain.model;

public record NodeResources(
        String cpu,
        String memory,
        String pods
) {}
