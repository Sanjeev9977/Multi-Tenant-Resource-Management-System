package com.example.multitenant.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.multitenant.config.TenantProperties;

@Component
public class TenantAccessValidator {
	
	@Autowired
    private TenantProperties tenantProperties;

    /**
     * Validate that the given JWT role and tenant match the current request context.
     *
     *  role          Role from JWT (e.g. SUPER_ADMIN, ADMIN)
     *  tokenTenant   Tenant encoded in JWT (e.g. masterdb or KVSR)
     *  headerTenant  Tenant from X-Tenant-ID header
     */
    public void validateAccess(String role, String tokenTenant, String headerTenant) {
        if (role == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing role in token");
        }

        //  Case 1: SuperAdmin
        if ("SUPER_ADMIN".equalsIgnoreCase(role)) {
            if (!tenantProperties.getDefaultTenant().equalsIgnoreCase(tokenTenant)) {
                System.err.println(" Invalid SuperAdmin token: wrong tenant = " + tokenTenant);
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "SuperAdmin token only valid for masterdb");
            }

            if (headerTenant != null && ! tenantProperties.getDefaultTenant().equalsIgnoreCase(headerTenant)) {
                System.err.println(" SuperAdmin cannot perform tenant actions. Header=" + headerTenant);
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "SuperAdmin cannot perform tenant actions");
            }

            //  SuperAdmin valid for masterdb actions
            System.out.println(" SuperAdmin authorized for masterdb operation");
            return;
        }

        //  Case 2: Tenant Admin / Tenant User
        if ("ADMIN".equalsIgnoreCase(role) || "USER".equalsIgnoreCase(role)) {
            if (headerTenant == null || tokenTenant == null) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing tenant information");
            }

            if (!headerTenant.equalsIgnoreCase(tokenTenant)) {
                System.err.println(" Tenant mismatch: Header=" + headerTenant + ", Token=" + tokenTenant);
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tenant ID mismatch between header and token");
            }

            //  Tenant-scoped access approved
            System.out.println(" Tenant access validated for: " + headerTenant);
            return;
        }

        // 🧩 Unknown role
        System.err.println(" Unknown role: " + role);
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unknown role: " + role);
    }
}
