package com.kubemanager.auth.domain.model;

import java.util.List;

public record Permission(
        String resource,
        List<String> actions
) {}
