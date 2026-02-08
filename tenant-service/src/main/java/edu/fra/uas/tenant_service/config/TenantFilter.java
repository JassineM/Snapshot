package edu.fra.uas.tenant_service.config;

import edu.fra.uas.tenant_service.service.TenantService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final Pattern TENANT_PATH = Pattern.compile("^/tenants/([^/]+)(/.*)?$");

    private final TenantService tenantService;

    public TenantFilter(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        final String path = request.getRequestURI();

        if (path.startsWith("/actuator") || path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs")) {
            filterChain.doFilter(request, response);
            return;
        }

        final Matcher matcher = TENANT_PATH.matcher(path);

        // Nicht tenant-scoped (z.B. POST /tenants oder GET /tenants)
        if (!matcher.find()) {
            filterChain.doFilter(request, response);
            return;
        }

        final String tenantKeyFromPath = matcher.group(1);
        final String tenantHeader = request.getHeader("X-Tenant-Id");

        try {
            if (tenantHeader == null || tenantHeader.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing X-Tenant-Id header");
            }
            if (!tenantHeader.equals(tenantKeyFromPath)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "X-Tenant-Id does not match tenantKey in path");
            }
            if (!tenantService.existsByTenantKey(tenantKeyFromPath)) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found: " + tenantKeyFromPath);
            }

            TenantContext.set(tenantKeyFromPath);
            filterChain.doFilter(request, response);

        } finally {
            TenantContext.clear();
        }
    }
}

