package com.guacadmin.service;

import com.guacadmin.dao.PagePermissionDao;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;
import com.guacadmin.service.impl.PermissionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PermissionServiceTest {
    private PagePermissionDao pagePermissionDao;
    private PermissionService permissionService;

    private final PageDefinition dashboard =
        new PageDefinition("DASHBOARD", "Dashboard", "Main", "/admin/dashboard", 10, true);
    private final PageDefinition users =
        new PageDefinition("USERS", "Manage Users", "Users", "/admin/users", 20, true);
    private final PageDefinition audit =
        new PageDefinition("AUDIT_LOG", "Audit Log", "Security", "/admin/audit", 30, true);

    @BeforeEach
    void setUp() {
        pagePermissionDao = mock(PagePermissionDao.class);
        permissionService = new PermissionServiceImpl(pagePermissionDao);
        when(pagePermissionDao.findAllPages()).thenReturn(List.of(dashboard, users, audit));
        when(pagePermissionDao.findPagesForRole(AppUser.Role.ADMIN)).thenReturn(List.of(dashboard, users, audit));
        when(pagePermissionDao.findPagesForRole(AppUser.Role.AUDITOR)).thenReturn(List.of(dashboard, audit));
        when(pagePermissionDao.findPagesForRole(AppUser.Role.USER)).thenReturn(List.of(dashboard));
    }

    @Test
    void adminCanAccessNestedUserManagementRoutes() {
        assertTrue(permissionService.canAccess(AppUser.Role.ADMIN, "/admin/users/create"));
        assertTrue(permissionService.canAccess(AppUser.Role.ADMIN, "/admin/users/delete/42"));
    }

    @Test
    void auditorCannotAccessUserManagement() {
        assertFalse(permissionService.canAccess(AppUser.Role.AUDITOR, "/admin/users"));
        assertTrue(permissionService.canAccess(AppUser.Role.AUDITOR, "/admin/audit"));
    }

    @Test
    void unknownRoutesAndMissingRolesAreDenied() {
        assertFalse(permissionService.canAccess(AppUser.Role.ADMIN, "/admin/unknown"));
        assertFalse(permissionService.canAccess(null, "/admin/dashboard"));
    }
}
