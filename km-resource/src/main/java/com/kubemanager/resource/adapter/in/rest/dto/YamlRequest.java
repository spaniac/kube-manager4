package com.kubemanager.resource.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record YamlRequest(
        @NotBlank String yaml
) {}
