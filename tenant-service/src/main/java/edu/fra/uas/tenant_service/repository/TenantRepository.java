package edu.fra.uas.tenant_service.repository;

import edu.fra.uas.tenant_service.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, Long> {
    boolean existsByTenantKey(String tenantKey);
}
