package com.kubemanager.devops.adapter.in.rest.dto;

import java.util.Map;

public record RunPipelineRequest(
        Map<String, String> params
) {}
