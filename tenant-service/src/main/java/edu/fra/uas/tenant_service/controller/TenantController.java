package edu.fra.uas.tenant_service.controller;

import edu.fra.uas.tenant_service.model.dto.TenantCreateRequest;
import edu.fra.uas.tenant_service.model.dto.TenantResponse;
import edu.fra.uas.tenant_service.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tenants")
public class TenantController {

    private final TenantService service;

    public TenantController(TenantService service) {
        this.service = service;
    }

    @PostMapping
    public TenantResponse create(@Valid @RequestBody TenantCreateRequest req) {
        return service.create(req);
    }

    @GetMapping
    public List<TenantResponse> list() {
        return service.list();
    }
}

