package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.PagePermissionDao;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.PageDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PagePermissionDaoImpl implements PagePermissionDao {
    private static final Logger log = LoggerFactory.getLogger(PagePermissionDaoImpl.class);

    @Override
    public List<PageDefinition> findAllPages() {
        String sql = "SELECT page_key, label, section_name, route_path, sort_order, active " +
            "FROM page_definition WHERE active = 1 ORDER BY sort_order";
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            List<PageDefinition> pages = new ArrayList<>();
            while (results.next()) pages.add(mapPage(results));
            return pages;
        } catch (SQLException e) {
            log.error("Failed to load page definitions", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<PageDefinition> findPagesForRole(AppUser.Role role) {
        String sql = "SELECT p.page_key, p.label, p.section_name, p.route_path, p.sort_order, p.active " +
            "FROM page_definition p JOIN role_page_permission r ON r.page_key = p.page_key " +
            "WHERE p.active = 1 AND r.role_name = ? AND r.allowed = 1 ORDER BY p.sort_order";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, role.name());
            try (ResultSet results = statement.executeQuery()) {
                List<PageDefinition> pages = new ArrayList<>();
                while (results.next()) pages.add(mapPage(results));
                return pages;
            }
        } catch (SQLException e) {
            log.error("Failed to load pages for role={}", role, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, Set<AppUser.Role>> findPermissionMatrix() {
        Map<String, Set<AppUser.Role>> matrix = new HashMap<>();
        String sql = "SELECT page_key, role_name FROM role_page_permission WHERE allowed = 1";
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            while (results.next()) {
                String pageKey = results.getString("page_key");
                AppUser.Role role = AppUser.Role.valueOf(results.getString("role_name"));
                matrix.computeIfAbsent(pageKey, key -> EnumSet.noneOf(AppUser.Role.class)).add(role);
            }
            return matrix;
        } catch (SQLException e) {
            log.error("Failed to load page permission matrix", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void savePermissionMatrix(Map<String, Set<AppUser.Role>> permissions) {
        String sql = "INSERT INTO role_page_permission (role_name, page_key, allowed) VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE allowed = VALUES(allowed)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String pageKey : permissions.keySet()) {
                for (AppUser.Role role : AppUser.Role.values()) {
                    statement.setString(1, role.name());
                    statement.setString(2, pageKey);
                    statement.setBoolean(3, permissions.get(pageKey).contains(role));
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        } catch (SQLException e) {
            log.error("Failed to save page permission matrix", e);
            throw new RuntimeException(e);
        }
    }

    private PageDefinition mapPage(ResultSet results) throws SQLException {
        return new PageDefinition(
            results.getString("page_key"),
            results.getString("label"),
            results.getString("section_name"),
            results.getString("route_path"),
            results.getInt("sort_order"),
            results.getBoolean("active")
        );
    }
}
