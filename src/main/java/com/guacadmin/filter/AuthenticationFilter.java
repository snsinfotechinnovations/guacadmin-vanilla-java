package com.guacadmin.filter;

import com.guacadmin.model.AppUser;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Guards /admin/* and /api/* paths.
 * Verifies the user is authenticated and (for admin-only paths) has ADMIN role.
 */
public class AuthenticationFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        String path = req.getServletPath();
        String username = (session != null) ? (String) session.getAttribute(AuthServiceImpl.SESSION_USER_KEY) : null;

        if (username == null || username.isBlank()) {
            log.debug("Unauthenticated access attempt to: {}", path);
            if (isApiPath(path)) {
                res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
            } else {
                res.sendRedirect(req.getContextPath() + "/login?redirect=" + encodeUrl(path));
            }
            return;
        }

        // Role-based access control
        String role = (String) session.getAttribute(AuthServiceImpl.SESSION_ROLE_KEY);
        if (isAdminOnlyPath(path) && !AppUser.Role.ADMIN.name().equals(role)) {
            log.warn("Forbidden access to {} by user '{}' with role {}", path, username, role);
            if (isApiPath(path)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Insufficient permissions");
            } else {
                res.sendRedirect(req.getContextPath() + "/admin/dashboard?error=forbidden");
            }
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isAdminOnlyPath(String path) {
        return path.startsWith("/admin/users") && (path.contains("/create") || path.contains("/delete")
            || path.contains("/edit") || path.contains("/lock") || path.contains("/unlock"));
    }

    private boolean isApiPath(String path) {
        return path.startsWith("/api/");
    }

    private String encodeUrl(String url) {
        return java.net.URLEncoder.encode(url, java.nio.charset.StandardCharsets.UTF_8);
    }
}
