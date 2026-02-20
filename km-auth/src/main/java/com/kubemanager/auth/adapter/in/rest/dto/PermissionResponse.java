package com.kubemanager.auth.adapter.in.rest.dto;

import java.util.List;

public record PermissionResponse(
        String resource,
        List<String> actions
) {}
