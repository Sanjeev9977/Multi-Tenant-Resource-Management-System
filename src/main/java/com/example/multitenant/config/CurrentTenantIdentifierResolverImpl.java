package com.example.multitenant.config;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CurrentTenantIdentifierResolverImpl implements CurrentTenantIdentifierResolver {
	
	@Autowired
    private TenantProperties tenantProperties;

     

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getCurrentTenant();
        System.out.println("🎯 Hibernate resolving tenant = " + tenantId);
        return tenantId != null ? tenantId : tenantProperties.getDefaultTenant();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}

