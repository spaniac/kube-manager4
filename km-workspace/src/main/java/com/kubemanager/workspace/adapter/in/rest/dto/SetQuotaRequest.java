package com.kubemanager.workspace.adapter.in.rest.dto;

public record SetQuotaRequest(
        String cpuLimit,
        String memoryLimit,
        Integer podLimit,
        int namespaceLimit,
        String storageLimit
) {}
