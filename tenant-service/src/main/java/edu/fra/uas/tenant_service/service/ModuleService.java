package edu.fra.uas.tenant_service.service;

import edu.fra.uas.tenant_service.model.Module;
import edu.fra.uas.tenant_service.model.PoVersion;
import edu.fra.uas.tenant_service.model.dto.ModuleCreateRequest;
import edu.fra.uas.tenant_service.model.dto.ModuleResponse;
import edu.fra.uas.tenant_service.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModuleService {

    private final ModuleRepository repo;
    private final PoVersionService poService;

    public ModuleService(ModuleRepository repo, PoVersionService poService) {
        this.repo = repo;
        this.poService = poService;
    }

    @Transactional
    public ModuleResponse create(Long poVersionId, ModuleCreateRequest req) {
        // tenant-safe, weil requirePo() ab Step 2 tenant-scoped ist
        PoVersion po = poService.requirePo(poVersionId);

        Module m = repo.save(new Module(
                req.moduleCode().trim(),
                req.name().trim(),
                req.ects(),
                req.weight(),
                po
        ));

        return new ModuleResponse(m.getId(), m.getModuleCode(), m.getName(), m.getEcts(), m.getWeight(), po.getId());
    }

    @Transactional(readOnly = true)
    public List<ModuleResponse> list(Long poVersionId) {
        // WICHTIG: tenant isolation erzwingen
        poService.requirePo(poVersionId);

        return repo.findAllByPoVersion_Id(poVersionId).stream()
                .map(m -> new ModuleResponse(
                        m.getId(),
                        m.getModuleCode(),
                        m.getName(),
                        m.getEcts(),
                        m.getWeight(),
                        m.getPoVersion().getId()
                ))
                .toList();
    }
}

