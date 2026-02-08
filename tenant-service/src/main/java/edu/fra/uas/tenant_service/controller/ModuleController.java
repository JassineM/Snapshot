package edu.fra.uas.tenant_service.controller;

import edu.fra.uas.tenant_service.model.dto.ModuleCreateRequest;
import edu.fra.uas.tenant_service.model.dto.ModuleResponse;
import edu.fra.uas.tenant_service.service.ModuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants/{tenantKey}/po-versions/{poVersionId}/modules")
public class ModuleController {

    private final ModuleService service;

    public ModuleController(ModuleService service) {
        this.service = service;
    }

    @PostMapping
    public ModuleResponse create(
            @PathVariable("tenantKey") String tenantKey,
            @PathVariable("poVersionId") Long poVersionId,
            @Valid @RequestBody ModuleCreateRequest req
    ) {
        // tenantKey wird durch TenantFilter (B) validiert und in TenantContext gesetzt
        return service.create(poVersionId, req);
    }

    @GetMapping
    public List<ModuleResponse> list(
            @PathVariable("tenantKey") String tenantKey,
            @PathVariable("poVersionId") Long poVersionId
    ) {
        return service.list(poVersionId);
    }
}
