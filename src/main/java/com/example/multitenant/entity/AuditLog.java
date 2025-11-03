package com.example.multitenant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK reference to User (optional for now, can be just stored as userId)
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String action;  // e.g. CREATED_RESOURCE, UPDATED_RESOURCE

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();
    
    @Column(name = "resourec_Id", nullable = false)
    private Long resourecId;

    public AuditLog() {}

    public AuditLog(Long userId, String action,Long resourecId) {
        this.userId = userId;
        this.action = action;
        this.resourecId=resourecId;
        this.timestamp = LocalDateTime.now();
    }

    // Getters & setters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public Long getResourecId() {
		return resourecId;
	}

	public void setResourecId(Long resourecId) {
		this.resourecId = resourecId;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
