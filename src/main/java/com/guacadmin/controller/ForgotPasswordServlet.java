package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String email = req.getParameter("email");
            if (email == null || email.isBlank()) {
                req.setAttribute("error", "Email is required");
                req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, res);
                return;
            }
            UserService userService = ServiceLocator.get(UserService.class);
            userService.initiatePasswordReset(email.trim(), req.getRemoteAddr());
            req.setAttribute("success", "If this email is registered, a reset link has been sent.");
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp").forward(req, res);
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }
}
