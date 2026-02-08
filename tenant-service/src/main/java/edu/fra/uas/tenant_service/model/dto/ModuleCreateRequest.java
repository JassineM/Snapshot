package edu.fra.uas.tenant_service.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ModuleCreateRequest(
        @NotBlank String moduleCode,
        @NotBlank String name,
        @Min(1) int ects,
        @Positive double weight
) {}

