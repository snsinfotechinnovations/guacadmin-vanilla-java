package com.guacadmin.dao;

import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface PagePermissionDao {
    List<PageDefinition> findAllPages();
    List<PageDefinition> findPagesForRole(AppUser.Role role);
    Map<String, Set<AppUser.Role>> findPermissionMatrix();
    void savePermissionMatrix(Map<String, Set<AppUser.Role>> permissions);
}
