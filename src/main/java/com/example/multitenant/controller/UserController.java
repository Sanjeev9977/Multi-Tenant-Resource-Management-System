package com.example.multitenant.controller;

import com.example.multitenant.config.TenantContext;
import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    //  POST /users → Create user (Admin only)
     
    @PostMapping
    public ResponseEntity<?> createUser(
            @RequestBody User user
    ) {
    	String tenantId=TenantContext.getCurrentTenant();
        System.out.println(" createUser for tenant: " + tenantId);

 

        String result = userService.createUser(tenantId, user);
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

    //  DELETE /users/{id} → Delete user (Admin only)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(
            @PathVariable Long id
    ) {
    	String tenantId=TenantContext.getCurrentTenant();
        System.out.println(" deleteUser request for ID: " + id + " in tenant: " + tenantId);

         
        String result = userService.deleteUser(tenantId, id);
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

    //  GET /users → List all users in tenant
    
    @GetMapping
    public ResponseEntity<?> listUsers(
    ) {
    	String tenantId=TenantContext.getCurrentTenant();
        System.out.println(" listUsers for tenant: " + tenantId);

       

        List<User> users = userService.getAllUsers(tenantId);
        return ResponseEntity.ok(users);
    }
}
