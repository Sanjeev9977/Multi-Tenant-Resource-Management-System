package com.example.multitenant.service;

import com.example.multitenant.config.SchemaBasedMultiTenantConnectionProvider;
import com.example.multitenant.config.TenantContext;
import com.example.multitenant.config.TenantProperties;
import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.repository.UserRepository;
import com.zaxxer.hikari.HikariDataSource;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

@Service
public class TenantService {

    @Autowired
    private SchemaBasedMultiTenantConnectionProvider connectionProvider;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    
	@Autowired
    private TenantProperties tenantProperties;

    /**
     * ✅ Create schema + DataSource + Tables + Default Admin for a new tenant
     */
    public void addTenant(String tenantId) throws SQLException {
        System.out.println(" Creating tenant: " + tenantId);

        // 1 Create schema in default datasource (master)
        try (Connection conn = connectionProvider.getDataSource(tenantProperties.getDefaultTenant()).getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE SCHEMA IF NOT EXISTS " + tenantId);
            System.out.println(" Schema created for tenant: " + tenantId);
        }

        // 2 Create new DataSource for tenant
        DataSource tenantDataSource = DataSourceBuilder.create()
                .driverClassName("org.h2.Driver")
                .url("jdbc:h2:mem:" + tenantId + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
                .username("sa")
                .password("")
                .build();

        //  Register this DataSource in the MultiTenantConnectionProvider
        connectionProvider.addDataSource(tenantId, tenantDataSource);

        //  Create tables and default admin
        createTablesForTenant(tenantId);

        System.out.println(" Tenant setup complete: " + tenantId);
    }

    /**
     *  Creates all entity tables in a tenant schema.
     */
    @Transactional
    private void createTablesForTenant(String tenantId) {
        System.out.println(" Creating tables for tenant: " + tenantId);

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.hbm2ddl.auto", "update")
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.url",
                        "jdbc:h2:mem:" + tenantId + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .build();

        try {
            MetadataSources sources = new MetadataSources(registry);
            List<Class<?>> entities = List.of(
                    com.example.multitenant.entity.User.class,
                    com.example.multitenant.entity.Resource.class,
                    com.example.multitenant.entity.AuditLog.class
            );
            entities.forEach(sources::addAnnotatedClass);

            Metadata metadata = sources.buildMetadata();
            metadata.buildSessionFactory().close();

            System.out.println(" Tables created successfully for tenant: " + tenantId);

           // createDefaultTenantAdmin(tenantId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("❌ Failed creating tables for tenant: " + tenantId, e);
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    /**
     *  Creates a default admin user for each new tenant.
     */
    public void createDefaultTenantAdmin(String tenantId) {
        try {
            TenantContext.setCurrentTenant(tenantId);

            String username = tenantId.toLowerCase() + ".admin";
            String password = tenantId.toLowerCase() + ".admin@123";

            if (userRepository.findByUsername(username).isPresent()) {
                System.out.println(" Default admin already exists for " + tenantId);
                return;
            }

            User admin = new User();
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole(Role.ADMIN);
            admin.setTenantId(tenantId);

            userRepository.save(admin);
            System.out.println("Default admin created: " + username + " (" + tenantId + ")");

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Failed creating default admin for " + tenantId);
        } finally {
            TenantContext.clear();
        }
    }

    /**
     *  Drop tenant schema and unregister its DataSource
     */
    public synchronized void dropTenant(String tenantId) throws SQLException {
        String safe = tenantId.replaceAll("[^a-zA-Z0-9_]", "_");
        try (Connection conn = connectionProvider.getDataSource(tenantProperties.getDefaultTenant()).getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DROP SCHEMA IF EXISTS " + safe);
            System.out.println(" Dropped schema for: " + safe);
        }

        DataSource ds = connectionProvider.removeDataSource(safe);
        if (ds instanceof HikariDataSource hikari) {
            hikari.close();
            System.out.println(" Closed pool for tenant: " + safe);
        }
    }
}
  