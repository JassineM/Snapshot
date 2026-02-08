package edu.fra.uas.tenant_service.model.dto;

import jakarta.validation.constraints.NotBlank;

public record PoCreateRequest(
        @NotBlank String version,
        @NotBlank String title
) {}
