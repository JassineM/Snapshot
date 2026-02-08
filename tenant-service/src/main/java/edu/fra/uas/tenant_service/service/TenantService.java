package edu.fra.uas.tenant_service.service;

import edu.fra.uas.tenant_service.model.Tenant;
import edu.fra.uas.tenant_service.model.dto.TenantCreateRequest;
import edu.fra.uas.tenant_service.model.dto.TenantResponse;
import edu.fra.uas.tenant_service.repository.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {

    private final TenantRepository repo;

    public TenantService(TenantRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public TenantResponse create(TenantCreateRequest req) {
        String key = req.tenantKey().trim();
        if (repo.existsByTenantKey(key)) {
            throw new IllegalArgumentException("tenantKey already exists: " + key);
        }
        Tenant t = repo.save(new Tenant(key, req.name().trim()));
        return new TenantResponse(t.getId(), t.getTenantKey(), t.getName());
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> list() {
        return repo.findAll().stream()
                .map(t -> new TenantResponse(t.getId(), t.getTenantKey(), t.getName()))
                .toList();
    }
    @Transactional(readOnly = true)
    public boolean existsByTenantKey(String tenantKey) {
        return repo.existsByTenantKey(tenantKey);
    }
}

