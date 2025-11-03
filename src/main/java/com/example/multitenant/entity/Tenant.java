package com.example.multitenant.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tenants") //  avoid reserved keyword 'Tenant'
public class Tenant {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

    @Column(nullable = false, unique = true)
    private String name; // tenant display name

    @Column(nullable = false, unique = true)
    private String schemaName; // schema associated with tenant

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSchemaName() {
        return schemaName;
    }

    public void setSchemaName(String schemaName) {
        this.schemaName = schemaName;
    }
}
