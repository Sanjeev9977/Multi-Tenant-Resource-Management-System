package com.example.multitenant.config;

import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.SuperAdmin;
import com.example.multitenant.repository.SuperAdminRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initSuperAdmin(SuperAdminRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin1").isEmpty()) {
                SuperAdmin sa = new SuperAdmin();
                sa.setUsername("admin1");
                sa.setRole(Role.SUPER_ADMIN);
                sa.setPassword(encoder.encode("admin123"));
                repo.save(sa);
                System.out.println("✅ Super Admin created: admin1 / admin123");
            }
        };
    }
}
