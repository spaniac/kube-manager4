package com.kubemanager.cluster.domain.model;

public record NodeResources(
        String cpu,
        String memory,
        String pods
) {}
