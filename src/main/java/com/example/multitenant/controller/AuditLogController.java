package com.example.multitenant.controller;

import com.example.multitenant.config.TenantContext;
import com.example.multitenant.entity.AuditLog;
import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.repository.UserRepository;
import com.example.multitenant.security.JwtAuthFilter;
import com.example.multitenant.service.AuditLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {
	
    @Autowired
    private  AuditLogService auditLogService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtAuthFilter jwtAuthFilter;

 

    // Admin-only endpoint
    @GetMapping
    public ResponseEntity<?> getAllAuditLogs() {
    String 	tenantId=TenantContext.getCurrentTenant();
    	System.out.println("in side AuditLogs");
    	Optional<User> userOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
        if (userOpt.isEmpty()) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(" Acting user not found in tenant: " + tenantId);
        }
        User creater = userOpt.get();

        
        if (!(creater.getRole() == Role.ADMIN )) {
           
        	return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(" Only ADMIN can get AuditLogs.");
           
        }
    	List<AuditLog> aduditlogs=auditLogService.getAllLogs();
        return ResponseEntity.status(HttpStatus.OK).body(aduditlogs);
    }
}
