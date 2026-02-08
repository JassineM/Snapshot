package edu.fra.uas.tenant_service.repository;

import edu.fra.uas.tenant_service.model.Module;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findAllByPoVersion_Id(Long poVersionId);
}

