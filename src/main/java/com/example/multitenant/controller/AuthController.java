package com.example.multitenant.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.multitenant.config.JwtUtil;
import com.example.multitenant.config.TenantContext;
import com.example.multitenant.config.TenantProperties;
import com.example.multitenant.entity.User;
import com.example.multitenant.entity.SuperAdmin;

import com.example.multitenant.repository.UserRepository;
import com.example.multitenant.service.TenantService;
import com.example.multitenant.repository.SuperAdminRepository;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private  TenantService tenantService;

    @Autowired
    private JwtUtil jwtUtil;
    
    
    
    @Autowired
    private  SuperAdminRepository superAdminRepository;
    
    @Autowired
    private TenantProperties tenantProperties;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        System.out.println(" Login attempt for: " + loginRequest.getUsername());
        String currentTenant = TenantContext.getCurrentTenant();
        if (currentTenant != null && !currentTenant.isEmpty()) {
            TenantContext.setCurrentTenant(currentTenant);
            System.out.println(" Switched TenantContext to: " + TenantContext.getCurrentTenant());
        }

        try {
             

           
            if (tenantProperties.getDefaultTenant().equalsIgnoreCase(currentTenant)) {
                Optional<SuperAdmin> sa = superAdminRepository.findByUsername(loginRequest.getUsername());
                if (sa.isPresent() && passwordEncoder.matches(loginRequest.getPassword(), sa.get().getPassword())) {
                    String token = jwtUtil.generateToken(sa.get().getUsername(), "SUPER_ADMIN", tenantProperties.getDefaultTenant());
                    return ResponseEntity.ok(" Token: " + token);
                }
            }

           
            System.out.println("inside auth login user 1:" + currentTenant);
            tenantService.createDefaultTenantAdmin(currentTenant); // may clear TenantContext
            User user = userRepository.findByUsername(loginRequest.getUsername()).orElse(null);
            if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return ResponseEntity.status(401).body(" Invalid username or password");
            }

            System.out.println("inside auth login user 2:" + currentTenant);
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), currentTenant); 
            return ResponseEntity.ok("✅ Token: " + token);

        } finally {
            TenantContext.clear();
        }
    }

    

    


}
