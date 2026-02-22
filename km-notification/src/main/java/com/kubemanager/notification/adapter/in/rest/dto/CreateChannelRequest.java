package com.kubemanager.notification.adapter.in.rest.dto;

import com.kubemanager.notification.domain.model.ChannelType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record CreateChannelRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull ChannelType channelType,
        @NotNull Map<String, String> config
) {}
