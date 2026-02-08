package edu.fra.uas.tenant_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "tenants", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tenant_key", columnNames = "tenant_key")
})
public class Tenant {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_key", nullable = false, length = 64)
    private String tenantKey; // e.g. ARCH_BA, SUCHT_MA

    @Column(nullable = false, length = 128)
    private String name;

    protected Tenant() {}

    public Tenant(String tenantKey, String name) {
        this.tenantKey = tenantKey;
        this.name = name;
    }

    public Long getId() { return id; }
    public String getTenantKey() { return tenantKey; }
    public String getName() { return name; }

    public void setName(String name) { this.name = name; }
}

