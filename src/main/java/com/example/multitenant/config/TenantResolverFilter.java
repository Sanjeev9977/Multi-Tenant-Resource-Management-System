package com.example.multitenant.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@Order(1) // ensure it runs before Spring Security
public class TenantResolverFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        //  Skip Tenant validation for login & H2 console
        if ( path.startsWith("/h2-console")) {
            chain.doFilter(request, response);
            return;
        }

        //  Require X-Tenant-ID header for all other requests
        String tenantId = request.getHeader("X-Tenant-ID");
        if (tenantId == null || tenantId.isBlank()) {
            System.err.println(" Missing X-Tenant-ID header for request: " + path);
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, " Missing required header: X-Tenant-ID");
            return;
        }

        // Set tenant context
        TenantContext.setCurrentTenant(tenantId);
        System.out.println(" TenantResolverFilter set tenant = " + tenantId);

        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
