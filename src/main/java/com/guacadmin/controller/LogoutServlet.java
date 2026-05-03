package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.service.AuthService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            String username = (String) session.getAttribute(AuthServiceImpl.SESSION_USER_KEY);
            String ip = req.getRemoteAddr();
            try {
                AuthService authService = ServiceLocator.get(AuthService.class);
                authService.logout(username, ip);
            } catch (Exception ignored) {}
            session.invalidate();
        }
        res.sendRedirect(req.getContextPath() + "/login?logout=true");
    }
}
