package com.example.multitenant.config;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver {
	
	@Autowired
    private TenantProperties tenantProperties;

    

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getCurrentTenant();
        return (tenantId != null) ? tenantId : tenantProperties.getDefaultTenant();
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}
