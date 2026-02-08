package edu.fra.uas.tenant_service.model.dto;

import jakarta.validation.constraints.NotBlank;

public record TenantCreateRequest(
        @NotBlank String tenantKey,
        @NotBlank String name
) {}

