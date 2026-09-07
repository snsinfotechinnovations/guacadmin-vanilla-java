package com.guacadmin.service;

import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface PermissionService {
    List<PageDefinition> getMenuForRole(AppUser.Role role);
    boolean canAccess(AppUser.Role role, String path);
    List<PageDefinition> getAllPages();
    Map<String, Set<AppUser.Role>> getPermissionMatrix();
    void savePermissionMatrix(Map<String, Set<AppUser.Role>> permissions);
}
