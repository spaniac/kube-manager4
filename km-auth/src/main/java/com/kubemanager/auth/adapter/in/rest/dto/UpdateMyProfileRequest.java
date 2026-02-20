package com.kubemanager.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateMyProfileRequest(
        @Email String email,
        @Size(max = 100) String displayName
) {}
