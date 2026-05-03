package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.dto.LoginResult;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.service.AuthService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class LoginServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(LoginServlet.class);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        // Already logged in → redirect to dashboard
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(AuthServiceImpl.SESSION_USER_KEY) != null) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String username = sanitize(req.getParameter("username"));
            String password = req.getParameter("password");

            if (username == null || password == null || username.isBlank() || password.isBlank()) {
                req.setAttribute("error", "Username and password are required");
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, res);
                return;
            }

            String ip = getClientIp(req);
            String ua = req.getHeader("User-Agent");

            AuthService authService = ServiceLocator.get(AuthService.class);
            LoginResult result = authService.login(username, password, ip, ua);

            if (result.isSuccess()) {
                // Invalidate old session, create new one (session fixation prevention)
                HttpSession oldSession = req.getSession(false);
                if (oldSession != null) oldSession.invalidate();
                HttpSession session = req.getSession(true);
                session.setAttribute(AuthServiceImpl.SESSION_USER_KEY, result.getUsername());
                session.setAttribute(AuthServiceImpl.SESSION_ROLE_KEY, result.getRole());
                session.setMaxInactiveInterval(1800); // 30 min

                String redirect = req.getParameter("redirect");
                if (redirect != null && !redirect.isBlank() && redirect.startsWith("/admin/")) {
                    res.sendRedirect(req.getContextPath() + redirect);
                } else {
                    res.sendRedirect(req.getContextPath() + "/admin/dashboard");
                }
            } else {
                req.setAttribute("error", result.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, res);
            }

        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    private String sanitize(String input) {
        return input != null ? input.trim() : null;
    }

    private String getClientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        return req.getRemoteAddr();
    }
}
