package com.example.multitenant.controller;

import com.example.multitenant.config.TenantContext;
import com.example.multitenant.entity.Resource;
import com.example.multitenant.entity.Role;
import com.example.multitenant.service.ResourceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resources")
public class ResourceController {

    @Autowired
    private ResourceService resourceService;
 
    public static class ResourceRequest {
        public String name;
        public String description;
        public Long ownerId;
    }

    @PostMapping
    public ResponseEntity<?> createResource(
            @RequestBody ResourceRequest request) {

         

         

        //  Perform creation
        String response = resourceService.createResource(request);

        //  Map return messages to proper HTTP codes
        if (response.startsWith("✅")) {
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } else if (response.startsWith("🚫")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        } else if (response.startsWith("❌")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateResource(
            @PathVariable Long id,
            @RequestBody Resource updatedResource) {

     

         
        //  Call service
        String result = resourceService.updateResource(id,  updatedResource);

        //  Interpret result message for HTTP response
        if (result.startsWith("✅")) {
            return ResponseEntity.ok(result); // success
        } else if (result.startsWith("🚫")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result); // permission issue
        } else if (result.startsWith("❌")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result); // not found / error
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result); // fallback
        }
    }


 //  DELETE resource (Admin / Manager only)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResource(
            @PathVariable Long id) {

 
 

        //  Perform deletion
        String result = resourceService.deleteResource(id);

        //  Return proper response message based on service result
        if (result.startsWith("✅")) {
            return ResponseEntity.ok(result);
        } else if (result.startsWith("🚫")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
        } else if (result.startsWith("❌")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
    
 //  GET /resources - List all resources (All roles)
    @GetMapping
    public ResponseEntity<?> getAllResources() {

 

        return ResponseEntity.ok(resourceService.getAllResources());
    }


    //  GET /resources/{id} - View a single resource (All roles)
    @GetMapping("/{id}")
    public ResponseEntity<?> getResourceById(
            @PathVariable Long id
             ) {
 

        var resource = resourceService.getResourceById(id);
        if (resource == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("❌ Resource not found with ID: " + id);
        }

        return ResponseEntity.ok(resource);
    }
    
    
    @GetMapping("/search")
    public Page<Resource> searchResources(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
    	 //  Allow ADMIN, MANAGER, and EMPLOYEE
 
    	
        String tenantId = TenantContext.getCurrentTenant();
        System.out.println("🔍 Searching resources in tenant: " + tenantId);

        return resourceService.searchResources(name, ownerId, tenantId, page, size);
    }


    
}
