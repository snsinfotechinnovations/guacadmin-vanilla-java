package com.guacadmin.filter;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Automatically captures all write operations (POST/PUT/DELETE) to the admin area.
 */
public class AuditFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AuditFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String method = req.getMethod();

        // Capture write ops only; reads are captured in individual services
        if ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method)) {
            var session = req.getSession(false);
            String username = session != null ? (String) session.getAttribute(AuthServiceImpl.SESSION_USER_KEY) : "ANONYMOUS";
            String ip = getClientIp(req);
            String path = req.getServletPath() + (req.getPathInfo() != null ? req.getPathInfo() : "");

            try {
                AuditService auditService = ServiceLocator.get(AuditService.class);
                auditService.log(null, username, resolveAction(path), path, ip,
                    req.getHeader("User-Agent"), method + " " + path);
            } catch (Exception e) {
                log.error("AuditFilter: failed to log action", e);
            }
        }

        chain.doFilter(request, response);
    }

    private AuditLog.ActionType resolveAction(String path) {
        if (path.contains("/users")) return AuditLog.ActionType.USER_UPDATE;
        if (path.contains("/connections")) return AuditLog.ActionType.CONNECTION_EDIT;
        return AuditLog.ActionType.USER_UPDATE; // fallback
    }

    private String getClientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
