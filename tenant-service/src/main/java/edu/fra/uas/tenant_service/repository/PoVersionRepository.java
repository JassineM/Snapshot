package edu.fra.uas.tenant_service.repository;

import edu.fra.uas.tenant_service.model.PoVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PoVersionRepository extends JpaRepository<PoVersion, Long> {

    List<PoVersion> findAllByTenantKey(String tenantKey);

    Optional<PoVersion> findByTenantKeyAndVersion(String tenantKey, String version);

    Optional<PoVersion> findByIdAndTenantKey(Long id, String tenantKey);
}

