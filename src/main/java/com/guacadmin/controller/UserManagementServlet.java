package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.AppException;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.model.AppUser;
import com.guacadmin.service.UserService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class UserManagementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String pathInfo = req.getPathInfo(); // e.g. /create, /edit/5, /lock/5

            UserService userService = ServiceLocator.get(UserService.class);

            if (pathInfo == null || pathInfo.equals("/")) {
                // List users
                int page = parseIntParam(req.getParameter("page"), 1);
                int pageSize = 20;
                req.setAttribute("users", userService.findAll(page, pageSize));
                req.setAttribute("totalUsers", userService.countAll());
                req.setAttribute("page", page);
                req.setAttribute("pageSize", pageSize);
                req.getRequestDispatcher("/WEB-INF/views/users/list.jsp").forward(req, res);

            } else if (pathInfo.equals("/create")) {
                req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, res);

            } else if (pathInfo.startsWith("/edit/")) {
                long id = Long.parseLong(pathInfo.substring(6));
                AppUser user = userService.findById(id)
                    .orElseThrow(() -> new AppException("User not found"));
                req.setAttribute("editUser", user);
                req.getRequestDispatcher("/WEB-INF/views/users/form.jsp").forward(req, res);

            } else {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/users/list.jsp").forward(req, res);
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String pathInfo = req.getPathInfo();
            String adminUsername = getSessionUsername(req);
            String ip = req.getRemoteAddr();
            UserService userService = ServiceLocator.get(UserService.class);

            if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/create")) {
                // Create user
                AppUser newUser = new AppUser();
                newUser.setUsername(req.getParameter("username").trim());
                newUser.setEmail(req.getParameter("email").trim());
                newUser.setPasswordHash(req.getParameter("password")); // raw; service hashes it
                newUser.setRole(AppUser.Role.valueOf(req.getParameter("role")));
                userService.createUser(newUser, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=created");

            } else if (pathInfo.startsWith("/edit/")) {
                long id = Long.parseLong(pathInfo.substring(6));
                AppUser user = userService.findById(id)
                    .orElseThrow(() -> new AppException("User not found"));
                user.setEmail(req.getParameter("email").trim());
                user.setRole(AppUser.Role.valueOf(req.getParameter("role")));
                user.setEnabled("on".equals(req.getParameter("enabled")));
                userService.updateUser(user, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=updated");

            } else if (pathInfo.startsWith("/delete/")) {
                long id = Long.parseLong(pathInfo.substring(8));
                userService.deleteUser(id, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=deleted");

            } else if (pathInfo.startsWith("/lock/")) {
                long id = Long.parseLong(pathInfo.substring(6));
                userService.lockUser(id, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=locked");

            } else if (pathInfo.startsWith("/unlock/")) {
                long id = Long.parseLong(pathInfo.substring(8));
                userService.unlockUser(id, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=unlocked");

            } else if (pathInfo.startsWith("/password/")) {
                long id = Long.parseLong(pathInfo.substring(10));
                String newPassword = req.getParameter("newPassword");
                userService.changePassword(id, newPassword, adminUsername, ip);
                res.sendRedirect(req.getContextPath() + "/admin/users?success=password_changed");

            } else {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, res);
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    private String getSessionUsername(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (String) session.getAttribute(AuthServiceImpl.SESSION_USER_KEY) : "UNKNOWN";
    }

    private int parseIntParam(String val, int defaultValue) {
        try { return val != null ? Integer.parseInt(val) : defaultValue; }
        catch (NumberFormatException e) { return defaultValue; }
    }
}
