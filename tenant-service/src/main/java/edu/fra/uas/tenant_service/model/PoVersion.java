package edu.fra.uas.tenant_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "po_versions", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tenant_po", columnNames = {"tenant_key", "version"})
})
public class PoVersion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="tenant_key", nullable = false, length = 64)
    private String tenantKey;

    @Column(nullable = false, length = 64)
    private String version; // e.g. "2023-10", "WiSe25"

    @Column(nullable = false, length = 256)
    private String title; // human readable

    protected PoVersion() {}

    public PoVersion(String tenantKey, String version, String title) {
        this.tenantKey = tenantKey;
        this.version = version;
        this.title = title;
    }

    public Long getId() { return id; }
    public String getTenantKey() { return tenantKey; }
    public String getVersion() { return version; }
    public String getTitle() { return title; }
}

