package com.example.multitenant.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import com.example.multitenant.config.TenantContext;

import java.io.IOException;

@Component
@Order(1)
public class TenantFilter implements Filter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    private static final String DEFAULT_TENANT = "masterdb";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = httpRequest.getRequestURI();

        //  Skip tenant enforcement for authentication and H2 console
        if (path.startsWith("/auth") || path.startsWith("/h2-console")) {
            chain.doFilter(request, response);
            return;
        }

        String tenantId = httpRequest.getHeader(TENANT_HEADER);

        // 🧩 Default behavior for missing tenant header
        if (tenantId == null || tenantId.isEmpty()) {

            // ❌ If endpoint is tenant-related, tenantId must be provided
            if (path.startsWith("/tenants")) {
                httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        " Missing Tenant ID in Request Header for /tenants");
                return;
            }

            // ✅ Otherwise, default to masterdb (for SuperAdmin use only)
            tenantId = DEFAULT_TENANT;
            System.out.println(" No X-Tenant-ID found, defaulting to tenant: " + DEFAULT_TENANT);
        }

        try {
            System.out.println(" Filter triggered! X-Tenant-ID = " + tenantId);
            TenantContext.setCurrentTenant(tenantId);
            System.out.println("TenantContext now = " + TenantContext.getCurrentTenant());
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
 