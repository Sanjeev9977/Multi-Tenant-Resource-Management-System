package com.example.multitenant.service;

import com.example.multitenant.config.TenantContext;
import com.example.multitenant.controller.ResourceController.ResourceRequest;
import com.example.multitenant.entity.Resource;
import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.repository.ResourceRepository;
import com.example.multitenant.repository.UserRepository;
import com.example.multitenant.security.JwtAuthFilter;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

 
import com.example.multitenant.specification.ResourceSpecification;

import org.springframework.data.domain.*;
 

@Service
public class ResourceService {

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private  AuditLogService  auditLogService;
    
    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    

    /**
     * Create resource — only ADMIN or MANAGER can create.
     */
    public String createResource(ResourceRequest request) {
        String tenantId = TenantContext.getCurrentTenant();
        System.out.println("🎯 Creating resource in tenant: " + tenantId);

        //  Step 1: Validate owner
        Optional<User> ownerOpt = userRepository.findById(request.ownerId);
        if (ownerOpt.isEmpty()) {
            return "❌ Owner not found in tenant: " + tenantId;
        }
        User owner = ownerOpt.get();

        //  Step 2: Validate acting user
        Optional<User> userOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
        if (userOpt.isEmpty()) {
            return "❌ User not found in tenant: " + tenantId;
        }
        User user = userOpt.get();

        //  Step 3: Role check
        if (!(user.getRole() == Role.ADMIN || user.getRole() == Role.MANAGER)) {
            // 🧩 Role mismatch validation
            return "🚫 Only ADMIN or MANAGER can create resources.";
        }
         


        //  Step 4: Create and save resource
        try {
        	long userResourceCount = resourceRepository.countByOwnerId(owner.getId());
        	if (userResourceCount >= 10) {
        	    return "🚫 Limit reached: A user can create only up to 10 resources.";
        	}
        	
        	long tenantResourceCount = resourceRepository.countByTenantId(tenantId);
        	if (tenantResourceCount >= 500) {
        	    return "🚫 Tenant limit reached: max 500 resources allowed per tenant.";
        	}

            Resource resource = new Resource(request.name, request.description, owner, tenantId);
            Resource saved = resourceRepository.save(resource);

            // Log the audit action (by acting user)
            auditLogService.logAction(saved.getOwner().getId(), "CREATED_RESOURCE", saved.getId());

            System.out.println("✅ Resource created by " + user.getRole() + ": " + saved.getName());
            return "✅ Resource created successfully: " + saved.getName();

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to create resource: " + e.getMessage();
        }
    }


    
    
    public String updateResource(Long resourceId, Resource updatedData) {
        String tenantId = TenantContext.getCurrentTenant();
        System.out.println("✏️ Updating resource in tenant: " + tenantId);

        //  Step 1: Validate user
        Optional<User> userOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
        if (userOpt.isEmpty()) {
            return "❌ User not found in tenant: " + tenantId;
        }
        User user = userOpt.get();

        //  Step 2: Role check
        if (!(user.getRole() == Role.ADMIN || user.getRole() == Role.MANAGER)) {
            return "🚫 Only ADMIN or MANAGER can update resources.";
        }
 

        // Step 3: Find existing resource
        Optional<Resource> resourceOpt = resourceRepository.findById(resourceId);
        if (resourceOpt.isEmpty()) {
            return "❌ Resource not found with ID: " + resourceId;
        }
        Resource existing = resourceOpt.get();

        //  Step 4: Update fields
        try {
            existing.setName(updatedData.getName());
            existing.setDescription(updatedData.getDescription());

            Resource updated = resourceRepository.save(existing);
            auditLogService.logAction(updated.getOwner().getId(), "UPDATED_RESOURCE", updated.getId());

            System.out.println(" Resource updated by " + user.getRole() + ": " + updated.getName());
            return "✅ Resource updated successfully: " + updated.getName();

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to update resource: " + e.getMessage();
        }
    }


 //  Soft Delete Resource
    public String deleteResource(Long resourceId) {
        String tenantId = TenantContext.getCurrentTenant();
        System.out.println("  Deleting resource in tenant: " + tenantId);

        try {
            // 🟢 Step 1: Validate acting user
            Optional<User> actingUserOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
            if (actingUserOpt.isEmpty()) {
                return "❌ Acting user not found in tenant: " + tenantId;
            }
            User actingUser = actingUserOpt.get();

            // 🟢 Step 2: Role check
            if (!(actingUser.getRole() == Role.ADMIN || actingUser.getRole() == Role.MANAGER)) {
                return "🚫 Only ADMIN or MANAGER can delete resources.";
            }
 

            // 🟢 Step 3: Find resource
            Optional<Resource> resourceOpt = resourceRepository.findById(resourceId);
            if (resourceOpt.isEmpty()) {
                return "❌ Resource not found with ID: " + resourceId;
            }
            Resource resource = resourceOpt.get();

            // 🟢 Step 4: Soft delete
            resource.setDeleted(true);
            resource.setDeletedAt(java.time.LocalDateTime.now());
            resourceRepository.save(resource); // ✅ safe soft delete
            auditLogService.logAction(resource.getOwner().getId(), "SOFT_DELETE_RESOURCE", resource.getId());

            System.out.println(" Soft deleted resource ID: " + resourceId);
            return "✅ Resource soft deleted successfully (ID: " + resourceId + ")";

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to delete resource: " + e.getMessage();
        }
    }

    
 // 🟢 Get all resources for current tenant
    public List<Resource> getAllResources() {
        String tenantId = TenantContext.getCurrentTenant();
        return resourceRepository.findAll(); // Automatically tenant-scoped
    }

    // 🟢 Get single resource by ID
    public Resource getResourceById(Long id) {
        String tenantId = TenantContext.getCurrentTenant();
        return resourceRepository.findById(id).orElse(null);
    }
    
    public Page<Resource> searchResources(String name, Long ownerId, String tenantId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return resourceRepository.findAll(ResourceSpecification.filter(name, ownerId, tenantId), pageable);
    }


    
}
