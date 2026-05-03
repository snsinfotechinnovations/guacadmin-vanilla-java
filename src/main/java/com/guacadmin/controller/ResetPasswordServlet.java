package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.AppException;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class ResetPasswordServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String token = req.getParameter("token");
        if (token == null || token.isBlank()) {
            res.sendRedirect(req.getContextPath() + "/login?error=invalid_token");
            return;
        }
        req.setAttribute("token", token);
        req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String token = req.getParameter("token");
            String newPassword = req.getParameter("newPassword");
            String confirmPassword = req.getParameter("confirmPassword");

            if (token == null || newPassword == null || newPassword.isBlank()) {
                req.setAttribute("error", "All fields are required");
                req.setAttribute("token", token);
                req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, res);
                return;
            }
            if (!newPassword.equals(confirmPassword)) {
                req.setAttribute("error", "Passwords do not match");
                req.setAttribute("token", token);
                req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, res);
                return;
            }
            if (newPassword.length() < 8) {
                req.setAttribute("error", "Password must be at least 8 characters");
                req.setAttribute("token", token);
                req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, res);
                return;
            }

            UserService userService = ServiceLocator.get(UserService.class);
            userService.completePasswordReset(token, newPassword);
            res.sendRedirect(req.getContextPath() + "/login?reset=success");

        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("token", req.getParameter("token"));
            req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, res);
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }
}
