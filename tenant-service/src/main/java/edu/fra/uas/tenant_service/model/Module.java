package edu.fra.uas.tenant_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "modules", indexes = {
        @Index(name = "idx_module_po", columnList = "po_version_id")
})
public class Module {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String moduleCode; // e.g. "MATH1"

    @Column(nullable = false, length = 256)
    private String name;

    @Column(nullable = false)
    private int ects;

    @Column(nullable = false)
    private double weight; // weighting factor

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "po_version_id", nullable = false)
    private PoVersion poVersion;

    protected Module() {}

    public Module(String moduleCode, String name, int ects, double weight, PoVersion poVersion) {
        this.moduleCode = moduleCode;
        this.name = name;
        this.ects = ects;
        this.weight = weight;
        this.poVersion = poVersion;
    }

    public Long getId() { return id; }
    public String getModuleCode() { return moduleCode; }
    public String getName() { return name; }
    public int getEcts() { return ects; }
    public double getWeight() { return weight; }
    public PoVersion getPoVersion() { return poVersion; }
}

