package com.guacadmin.service.impl;

import com.guacadmin.dao.PagePermissionDao;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;
import com.guacadmin.service.PermissionService;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PermissionServiceImpl implements PermissionService {
    private final PagePermissionDao pagePermissionDao;

    public PermissionServiceImpl(PagePermissionDao pagePermissionDao) {
        this.pagePermissionDao = pagePermissionDao;
    }

    @Override
    public List<PageDefinition> getMenuForRole(AppUser.Role role) {
        return pagePermissionDao.findPagesForRole(role);
    }

    @Override
    public boolean canAccess(AppUser.Role role, String path) {
        if (role == null || path == null) return false;
        return pagePermissionDao.findAllPages().stream()
            .filter(PageDefinition::isActive)
            .filter(page -> matches(page.getRoute(), path))
            .max(Comparator.comparingInt(page -> page.getRoute().length()))
            .map(page -> pagePermissionDao.findPagesForRole(role).stream()
                .anyMatch(allowed -> allowed.getKey().equals(page.getKey())))
            .orElse(false);
    }

    @Override
    public List<PageDefinition> getAllPages() {
        return pagePermissionDao.findAllPages();
    }

    @Override
    public Map<String, Set<AppUser.Role>> getPermissionMatrix() {
        return pagePermissionDao.findPermissionMatrix();
    }

    @Override
    public void savePermissionMatrix(Map<String, Set<AppUser.Role>> permissions) {
        permissions.computeIfAbsent("PERMISSIONS", key -> EnumSet.noneOf(AppUser.Role.class))
            .add(AppUser.Role.ADMIN);
        pagePermissionDao.savePermissionMatrix(permissions);
    }

    private boolean matches(String route, String path) {
        return path.equals(route) || path.startsWith(route + "/");
    }
}
