package com.example.multitenant.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TenantProperties {

    @Value("${multitenancy.default-tenant}")
    private String defaultTenant;

    public String getDefaultTenant() {
        return defaultTenant;
    }
}
