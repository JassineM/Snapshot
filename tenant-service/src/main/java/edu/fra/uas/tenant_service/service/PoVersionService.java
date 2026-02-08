package edu.fra.uas.tenant_service.service;

import edu.fra.uas.tenant_service.config.TenantContext;
import edu.fra.uas.tenant_service.model.PoVersion;
import edu.fra.uas.tenant_service.model.dto.PoCreateRequest;
import edu.fra.uas.tenant_service.model.dto.PoResponse;
import edu.fra.uas.tenant_service.repository.PoVersionRepository;
import edu.fra.uas.tenant_service.repository.TenantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PoVersionService {

    private final PoVersionRepository repo;
    private final TenantRepository tenantRepo;

    public PoVersionService(PoVersionRepository repo, TenantRepository tenantRepo) {
        this.repo = repo;
        this.tenantRepo = tenantRepo;
    }

    private String requireTenantContext() {
        String tenantKey = TenantContext.get();
        if (tenantKey == null || tenantKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing tenant context");
        }
        return tenantKey;
    }

    private void requireTenantMatch(String tenantKey) {
        String ctx = requireTenantContext();
        if (!ctx.equals(tenantKey)) {
            // Client sendet tenantKey, der nicht zum gesetzten Context passt -> Governance-Verstoß
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tenant mismatch between context and request");
        }
    }

    @Transactional
    public PoResponse create(String tenantKey, PoCreateRequest req) {
        requireTenantMatch(tenantKey);

        if (!tenantRepo.existsByTenantKey(tenantKey)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown tenant: " + tenantKey);
        }

        String version = req.version().trim();
        if (repo.findByTenantKeyAndVersion(tenantKey, version).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "PO version already exists for tenant " + tenantKey + ": " + version
            );
        }

        PoVersion po = repo.save(new PoVersion(tenantKey, version, req.title().trim()));
        return new PoResponse(po.getId(), po.getTenantKey(), po.getVersion(), po.getTitle());
    }

    @Transactional(readOnly = true)
    public List<PoResponse> list(String tenantKey) {
        requireTenantMatch(tenantKey);

        return repo.findAllByTenantKey(tenantKey).stream()
                .map(po -> new PoResponse(po.getId(), po.getTenantKey(), po.getVersion(), po.getTitle()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PoVersion requirePo(Long poVersionId) {
        String tenantKey = requireTenantContext();

        return repo.findByIdAndTenantKey(poVersionId, tenantKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "PO version not found"));
    }
}


