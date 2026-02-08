package edu.fra.uas.tenant_service.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.fra.uas.tenant_service.model.dto.PoCreateRequest;
import edu.fra.uas.tenant_service.model.dto.PoResponse;
import edu.fra.uas.tenant_service.service.PoVersionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tenants/{tenantKey}/po-versions")
public class PoVersionController {

    private final PoVersionService service;

    public PoVersionController(PoVersionService service) {
        this.service = service;
    }

    @PostMapping
    public PoResponse create(@PathVariable("tenantKey") String tenantKey,@Valid @RequestBody PoCreateRequest req) {
        return service.create(tenantKey.trim(), req);
    }

    @GetMapping
    public List<PoResponse> list(@PathVariable("tenantKey") String tenantKey) {
        return service.list(tenantKey.trim());
    }
}


