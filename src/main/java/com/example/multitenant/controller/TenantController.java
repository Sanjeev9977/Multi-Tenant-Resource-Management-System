package com.example.multitenant.controller;

 
import com.example.multitenant.config.TenantContext;
import com.example.multitenant.entity.Tenant;

import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.SuperAdmin;
import com.example.multitenant.repository.SuperAdminRepository;
import com.example.multitenant.repository.TenantRepository;
import com.example.multitenant.security.JwtAuthFilter;
import com.example.multitenant.service.TenantService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/tenants")
public class TenantController {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private  TenantService tenantService;
    
    @Autowired
    private SuperAdminRepository superAdminRepository;
    
    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    
 

    @PostMapping
    public ResponseEntity<?> addTenant(
            @RequestBody Tenant tenant
    ) {
        //  Step 2: Validate acting user (the one performing delete)
    	String tenantId=TenantContext.getCurrentTenant();
    	
        Optional<SuperAdmin> actingUserOpt = superAdminRepository.findByUsername(jwtAuthFilter.getSuperAdmin().getUsername());
        if (actingUserOpt.isEmpty()) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("❌ Acting user not found in tenant: " + tenantId);
             
        }
        SuperAdmin creater = actingUserOpt.get();

        //  Step 3: Role validation
        if (creater.getRole() != Role.SUPER_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(" Only SUPER_ADMINs can create tenants.");
        }
    	
 

        try {
            Tenant savedTenant = tenantRepository.save(tenant);
            String safeSchemaName = tenant.getSchemaName().replaceAll("[^a-zA-Z0-9_]", "_");
            tenantService.addTenant(safeSchemaName);
            
            
            System.out.println(" Tenant created and registered: " + safeSchemaName);
            return ResponseEntity.ok(" Tenant created successfully: " + savedTenant.getName());

        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(" Error creating tenant schema: " + e.getMessage());
        }
    }


    //  DELETE TENANT — Only SUPER_ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTenant(
            @PathVariable Long id
    ) {
       String tenantId=TenantContext.getCurrentTenant();
    	
        Optional<SuperAdmin> actingUserOpt = superAdminRepository.findByUsername(jwtAuthFilter.getSuperAdmin().getUsername());
        if (actingUserOpt.isEmpty()) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(" Acting user not found in tenant: " + tenantId);
             
        }
        SuperAdmin creater = actingUserOpt.get();

        //  Step 3: Role validation
        if (creater.getRole() != Role.SUPER_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(" Only SUPER_ADMINs can delete tenants.");
        }

        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));

        try {
        	tenantService.dropTenant(tenant.getSchemaName());
            tenantRepository.delete(tenant);

            System.out.println(" Tenant deleted successfully: " + tenant.getSchemaName());
            return ResponseEntity.ok(" Tenant deleted successfully: " + tenant.getName());

        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(" Error deleting tenant schema: " + e.getMessage());
        }
    }

    //  LIST TENANTS — Only SUPER_ADMIN
    @GetMapping
    public ResponseEntity<?> getAllTenants(
    ) {
String tenantId=TenantContext.getCurrentTenant();
    	
        Optional<SuperAdmin> actingUserOpt = superAdminRepository.findByUsername(jwtAuthFilter.getSuperAdmin().getUsername());
        if (actingUserOpt.isEmpty()) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(" Acting user not found in tenant: " + tenantId);
             
        }
        SuperAdmin creater = actingUserOpt.get();

        //  Step 3: Role validation
        if (creater.getRole() != Role.SUPER_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(" Only SUPER_ADMINs can get list of tenants.");
        }

        List<Tenant> tenants = tenantRepository.findAll();
        return ResponseEntity.ok(tenants);
    }

    //  RELOAD TENANTS — Only SUPER_ADMIN
    @GetMapping("/reload")
    public ResponseEntity<?> reloadTenants(
    ) {
String tenantId=TenantContext.getCurrentTenant();
    	
        Optional<SuperAdmin> actingUserOpt = superAdminRepository.findByUsername(jwtAuthFilter.getSuperAdmin().getUsername());
        if (actingUserOpt.isEmpty()) {
        	return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(" Acting user not found in tenant: " + tenantId);
             
        }
        SuperAdmin creater = actingUserOpt.get();

        //  Step 3: Role validation
        if (creater.getRole() != Role.SUPER_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(" Only SUPER_ADMINs can reload tenants.");
        }
        List<Tenant> tenants = tenantRepository.findAll();
        tenants.forEach(t -> {
            try {
            	tenantService.addTenant(t.getSchemaName());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        return ResponseEntity.ok(" Reloaded " + tenants.size() + " tenants into memory!");
    }
}
 