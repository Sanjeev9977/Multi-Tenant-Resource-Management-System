package com.example.multitenant.config;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.engine.jdbc.connections.spi.AbstractDataSourceBasedMultiTenantConnectionProviderImpl;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.User;
import com.example.multitenant.repository.UserRepository;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Component
public class SchemaBasedMultiTenantConnectionProvider extends AbstractDataSourceBasedMultiTenantConnectionProviderImpl {
	
	
  
    

    private final DataSource defaultDataSource;
    private final Map<String, DataSource> dataSources = new HashMap<>();
    
    
    public DataSource getDataSource(String tenantId) {
        return dataSources.get(tenantId);
    }

    public DataSource removeDataSource(String tenantId) {
        return dataSources.remove(tenantId);
    }
    public void addDataSource(String tenantId, DataSource dataSource) {
        dataSources.put(tenantId, dataSource);
        System.out.println("Added new DataSource for tenant: " + tenantId);
    }


    @Autowired
    public SchemaBasedMultiTenantConnectionProvider(DataSource defaultDataSource) {
        this.defaultDataSource = defaultDataSource;
        dataSources.put("masterdb", defaultDataSource);
    }

    @Override
    protected DataSource selectAnyDataSource() {
        return defaultDataSource;
    }

 
    @Override
    protected DataSource selectDataSource(Object tenantIdentifier) {
        if (tenantIdentifier == null) {
            return defaultDataSource;
        }

        String tenantId = tenantIdentifier.toString();

        //  Reject deleted or non-existent tenants
        if (!dataSources.containsKey(tenantId)) {
            System.err.println("❌ Tenant not found or deleted: " + tenantId);
            throw new RuntimeException("🚫 Tenant not found or deleted: " + tenantId);
        }

        return dataSources.get(tenantId);
    }


    /**
     * Creates a new schema and initializes it for a new tenant (H2 version)
     */
    public void addTenant(String tenantId) throws SQLException {
        try (Connection conn = defaultDataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            //  Create schema (H2 supports CREATE SCHEMA)
            stmt.execute("CREATE SCHEMA IF NOT EXISTS " + tenantId);
        }

        //  Build tenant-specific H2 DataSource
        DataSource tenantDataSource = DataSourceBuilder.create()
                .driverClassName("org.h2.Driver")
                .url("jdbc:h2:mem:" + tenantId + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
                .username("sa")
                .password("")
                .build();

        dataSources.put(tenantId, tenantDataSource);

        //  Create necessary tables
        createTablesForTenant(tenantId);

        System.out.println("✅ Tenant schema created and initialized: " + tenantId);
    }



    private void createTablesForTenant(String tenantId) {
        System.out.println("createTablesForTenant inside " + tenantId);

        //  Create a temporary registry for the tenant schema
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.hbm2ddl.auto", "update") // auto-creates tables
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.url",
                        "jdbc:h2:mem:" + tenantId + ";MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .build();

        try {
            MetadataSources sources = new MetadataSources(registry);
         //  Define entities in creation order
            List<Class<?>> entitiesInOrder = List.of(
                com.example.multitenant.entity.User.class,
                com.example.multitenant.entity.Resource.class,
                com.example.multitenant.entity.AuditLog.class
                // Add more later if needed
            );

            //  Register entities in order
            entitiesInOrder.forEach(sources::addAnnotatedClass);


            Metadata metadata = sources.buildMetadata();

            //  This triggers Hibernate to apply hbm2ddl.auto = update
            metadata.buildSessionFactory().close();
            

            System.out.println(" Tables created successfully for tenant: " + tenantId);
            
         // 🆕 Use repository approach instead of JDBC
           // createDefaultTenantAdmin(tenantId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error creating tables for tenant: " + tenantId, e);
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }

        System.out.println("createTablesForTenant end " + tenantId);
    }
    


     
    



    public synchronized void dropTenantSchema(String tenantId) throws SQLException {
        String safeSchema = tenantId.replaceAll("[^a-zA-Z0-9_]", "_");

        try (Connection conn = defaultDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DROP SCHEMA IF EXISTS `" + safeSchema + "`");
            System.out.println("🗑 Tenant schema dropped: " + safeSchema);
        }

        //  Properly close and unregister the DataSource
        DataSource ds = dataSources.remove(safeSchema);
        if (ds instanceof HikariDataSource hikari) {
            hikari.close();
            System.out.println(" Closed Hikari pool for tenant: " + safeSchema);
        }

        System.out.println("🚫 Tenant unregistered completely: " + safeSchema);
    }


}
 