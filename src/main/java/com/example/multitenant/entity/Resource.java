package com.example.multitenant.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(
	    name = "resources",
	    indexes = {
	        @Index(name = "idx_resource_tenant_id", columnList = "tenant_id"),
	        @Index(name = "idx_resource_name", columnList = "name")
	    }
	)
@SQLDelete(sql = "UPDATE resources SET deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted = false")
public class Resource extends SoftDeletable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User owner;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    public Resource() {}

    public Resource(String name, String description, User owner, String tenantId) {
        this.name = name;
        this.description = description;
        this.owner = owner;
        this.tenantId = tenantId;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
}
 