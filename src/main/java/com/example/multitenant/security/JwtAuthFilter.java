/*
 * package com.example.multitenant.security;
 * 
 * import com.example.multitenant.config.JwtUtil; import
 * com.example.multitenant.config.TenantContext; import io.jsonwebtoken.Claims;
 * import io.jsonwebtoken.JwtException; import jakarta.servlet.FilterChain;
 * import jakarta.servlet.ServletException; import
 * jakarta.servlet.http.HttpServletRequest; import
 * jakarta.servlet.http.HttpServletResponse; import
 * org.springframework.beans.factory.annotation.Autowired; import
 * org.springframework.security.authentication.
 * UsernamePasswordAuthenticationToken; import
 * org.springframework.security.core.context.SecurityContextHolder; import
 * org.springframework.security.web.authentication.
 * WebAuthenticationDetailsSource; import
 * org.springframework.stereotype.Component; import
 * org.springframework.web.filter.OncePerRequestFilter;
 * 
 * import java.io.IOException; import java.util.List;
 * 
 * @Component public class JwtAuthFilter extends OncePerRequestFilter {
 * 
 * @Autowired private JwtUtil jwtUtil;
 * 
 * @Override protected void doFilterInternal(HttpServletRequest request,
 * HttpServletResponse response, FilterChain filterChain) throws
 * ServletException, IOException {
 * 
 * final String authHeader = request.getHeader("Authorization");
 * 
 * if (authHeader == null || !authHeader.startsWith("Bearer ")) {
 * filterChain.doFilter(request, response); return; }
 * 
 * String jwt = authHeader.substring(7); Claims claims;
 * 
 * // ✅ Parse and validate JWT try { claims = jwtUtil.validateToken(jwt); }
 * catch (JwtException e) {
 * response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
 * return; }
 * 
 * String username = claims.getSubject(); String role = claims.get("role",
 * String.class); String tenantFromToken = claims.get("tenantId", String.class);
 * // ✅ correct claim name
 * 
 * System.out.println("✅ JWT verified for user: " + username + " | Role: " +
 * role + " | Tenant: " + tenantFromToken);
 * 
 * // ✅ Tenant validation logic String tenantHeader =
 * request.getHeader("X-Tenant-ID");
 * 
 * if ("SUPER_ADMIN".equals(role)) { // super admin tokens are only valid for
 * masterdb TenantContext.setCurrentTenant("masterdb"); // ✅ ensure context for
 * master operations } else { // tenant users must have matching tenant header
 * if (tenantHeader == null || !tenantHeader.equalsIgnoreCase(tenantFromToken))
 * { System.err.println("🚫 Tenant mismatch: Header=" + tenantHeader +
 * ", Token=" + tenantFromToken);
 * response.sendError(HttpServletResponse.SC_FORBIDDEN,
 * "Tenant ID mismatch between header and token"); return; }
 * TenantContext.setCurrentTenant(tenantFromToken); // ✅ ensure correct tenant
 * context }
 * 
 * // ✅ Set authentication context UsernamePasswordAuthenticationToken authToken
 * = new UsernamePasswordAuthenticationToken(username, null, List.of(() ->
 * role)); authToken.setDetails(new
 * WebAuthenticationDetailsSource().buildDetails(request));
 * SecurityContextHolder.getContext().setAuthentication(authToken);
 * 
 * filterChain.doFilter(request, response);
 * 
 * // ✅ Always clear thread-local context after request completes
 * TenantContext.clear(); } }
 */
package com.example.multitenant.security;

import com.example.multitenant.config.JwtUtil;
import com.example.multitenant.entity.Role;
import com.example.multitenant.entity.SuperAdmin;
import com.example.multitenant.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private TenantAccessValidator tenantAccessValidator;
    
    private String username="";
    private String role="";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);
        Claims claims;

        try {
            claims = jwtUtil.validateToken(jwt);
        } catch (JwtException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid JWT token");
            return;
        }

 
        
         username = claims.getSubject();
         role = claims.get("role", String.class);
        String tokenTenant = claims.get("tenant", String.class);
        String headerTenant = request.getHeader("X-Tenant-ID");

        System.out.println(" JWT verified for user: " + username +
                " | Role: " + role + " | Tenant: " + tokenTenant);
        
        try {
            tenantAccessValidator.validateAccess(role, tokenTenant, headerTenant);
        } catch (ResponseStatusException ex) {
            response.sendError(ex.getStatusCode().value(), ex.getReason());
            return;
        }

         
        //  Register user in SecurityContext
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, null, List.of(() -> role));
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);

        filterChain.doFilter(request, response);
    }
    
    public User getUser() {
    	User user=new User();
    	user.setUsername(username);
    	user.setRole(Role.valueOf(role));
    	return user;
    }
    
    public SuperAdmin getSuperAdmin() {
    	
    	SuperAdmin superAdmin=new SuperAdmin();
    	superAdmin.setUsername(username);
    	superAdmin.setRole(Role.valueOf(role));
    	
    	return superAdmin;
    }
}
