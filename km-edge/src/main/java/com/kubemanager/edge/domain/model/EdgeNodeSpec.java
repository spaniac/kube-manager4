package com.kubemanager.edge.domain.model;

public record EdgeNodeSpec(
        String architecture,
        String os,
        String region,
        String location
) {}
