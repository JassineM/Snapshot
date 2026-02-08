package edu.fra.uas.tenant_service.model.dto;

public record ModuleResponse(Long id, String moduleCode, String name, int ects, double weight, Long poVersionId) {}
