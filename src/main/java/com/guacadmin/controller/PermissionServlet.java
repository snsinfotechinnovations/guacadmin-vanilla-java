package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;
import com.guacadmin.service.PermissionService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PermissionServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PermissionService service = ServiceLocator.get(PermissionService.class);
        request.setAttribute("permissionPages", service.getAllPages());
        request.setAttribute("permissionRoles", AppUser.Role.values());
        request.setAttribute("permissionMatrix", service.getPermissionMatrix());
        request.getRequestDispatcher("/WEB-INF/views/admin/permissions.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PermissionService service = ServiceLocator.get(PermissionService.class);
        List<PageDefinition> pages = service.getAllPages();
        Map<String, Set<AppUser.Role>> permissions = new HashMap<>();

        for (PageDefinition page : pages) {
            Set<AppUser.Role> roles = EnumSet.noneOf(AppUser.Role.class);
            for (AppUser.Role role : AppUser.Role.values()) {
                if (request.getParameter(permissionName(page, role)) != null) roles.add(role);
            }
            permissions.put(page.getKey(), roles);
        }
        service.savePermissionMatrix(permissions);
        response.sendRedirect(request.getContextPath() + "/admin/permissions?saved=true");
    }

    private String permissionName(PageDefinition page, AppUser.Role role) {
        return "permission_" + page.getKey() + "_" + role.name();
    }
}
