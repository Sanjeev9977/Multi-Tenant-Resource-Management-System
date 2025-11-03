package com.example.multitenant.service;

import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.repository.UserRepository;
import com.example.multitenant.security.JwtAuthFilter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtAuthFilter jwtAuthFilter;
     

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,JwtAuthFilter jwtAuthFilter) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtAuthFilter=jwtAuthFilter;
  
    }

    //  Create user (ADMIN only)
    public String createUser(String tenantId, User user) {
        System.out.println(" Creating user in tenant: " + tenantId);

         

        try {
        	 
        	 
        	
            Optional<User> userOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
            if (userOpt.isEmpty()) {
                return "❌ User not found in tenant: " + tenantId;
            }
            User creater = userOpt.get();

            //  Step 3: Role check
            if (!(creater.getRole() == Role.ADMIN )) {
                //  Role mismatch validation
                return "🚫 Only ADMIN  can add users.";
            }
            
			
			  long tenantUserCount = userRepository.countByTenantId(tenantId); if
			  (tenantUserCount >= 50) { return
			  "🚫 Tenant limit reached: max 50 users allowed per tenant."; }
			 
        	 
            user.setTenantId(tenantId);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            User savedUser = userRepository.save(user);

             System.out.println("login :"+jwtAuthFilter.getUser().getUsername());
             
                 
           

            System.out.println(" User created: " + savedUser.getUsername());
            return "✅ User created successfully: " + savedUser.getUsername();

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to create user: " + e.getMessage();
        }
    }

 // ✅ Soft Delete user (ADMIN only)
    public String deleteUser(String tenantId, Long userId) {
        System.out.println(" Deleting user ID: " + userId + " from tenant: " + tenantId);
        try {
            //  Step 1: Fetch the target user
            Optional<User> userOpt = userRepository.findById(userId)
                    .filter(u -> u.getTenantId().equals(tenantId));

            if (userOpt.isEmpty()) {
                return "❌ User not found for tenant: " + tenantId;
            }

            //  Step 2: Validate acting user (the one performing delete)
            Optional<User> actingUserOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
            if (actingUserOpt.isEmpty()) {
                return "❌ Acting user not found in tenant: " + tenantId;
            }
            User creater = actingUserOpt.get();

            //  Step 3: Role validation
            if (creater.getRole() != Role.ADMIN) {
                return "🚫 Only ADMIN can delete users.";
            }
             
            //  Step 4: Soft delete
            User userToDelete = userOpt.get();
            userToDelete.setDeleted(true);
            userToDelete.setDeletedAt(java.time.LocalDateTime.now());
            userRepository.save(userToDelete); //  update instead of delete()

            System.out.println(" Soft deleted user: " + userToDelete.getUsername());
            return "✅ User soft deleted successfully: " + userToDelete.getUsername();

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Failed to delete user: " + e.getMessage();
        }
    }


    //  Get all users within tenant
    public List<User> getAllUsers(String tenantId) {
    	
    	//  Step 2: Validate acting user (the one performing delete)
        Optional<User> actingUserOpt = userRepository.findByUsername(jwtAuthFilter.getUser().getUsername());
        if (actingUserOpt.isEmpty()) {
             new RuntimeException("❌ Acting user not found in tenant: " + tenantId);
             
        }
        User creater = actingUserOpt.get();

        //  Step 3: Role validation
        if (creater.getRole() != Role.ADMIN) {
        	new RuntimeException("🚫 Only ADMIN can get detailes of  users.");
        }
    	
        System.out.println(" Fetching all users for tenant: " + tenantId);
        return userRepository.findByTenantId(tenantId);
    }
}
