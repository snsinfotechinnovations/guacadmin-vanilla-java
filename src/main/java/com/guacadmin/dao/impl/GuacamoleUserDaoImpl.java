package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.GuacamoleUserDao;
import com.guacadmin.model.GuacamoleUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GuacamoleUserDaoImpl implements GuacamoleUserDao {

    private static final Logger log = LoggerFactory.getLogger(GuacamoleUserDaoImpl.class);

    private static final String BASE_SELECT =
        "SELECT e.entity_id, u.user_id, e.name AS username, u.password_hash, u.password_salt, " +
        "u.disabled, u.expired, u.access_window_start, u.access_window_end, " +
        "u.valid_from, u.valid_until, u.timezone, u.full_name, u.email_address, u.organization " +
        "FROM guacamole_user u JOIN guacamole_entity e ON u.entity_id = e.entity_id ";

    @Override
    public List<GuacamoleUser> findAll(int page, int pageSize) {
        String sql = BASE_SELECT + "ORDER BY e.name LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public int countAll() {
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM guacamole_user")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<GuacamoleUser> findByEntityId(Long entityId) {
        String sql = BASE_SELECT + "WHERE e.entity_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, entityId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<GuacamoleUser> findByUsername(String username) {
        String sql = BASE_SELECT + "WHERE e.name = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleUser> findTopUsersBySessionCount(int limit) {
        String sql = BASE_SELECT +
            "JOIN guacamole_connection_history h ON e.entity_id = h.user_id " +
            "GROUP BY e.entity_id ORDER BY COUNT(h.history_id) DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleUser> findUsersWithFailedLogins(int minFailures) {
        // Guacamole doesn't store failed login count natively; this joins to admin audit log
        String sql = BASE_SELECT +
            "JOIN guacamole_entity e2 ON e2.entity_id = e.entity_id " +
            "WHERE (SELECT COUNT(*) FROM admin_audit_log a WHERE a.action='LOGIN_FAILURE' AND a.target=e.name) >= ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, minFailures);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<GuacamoleUser> mapResults(ResultSet rs) throws SQLException {
        List<GuacamoleUser> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    private GuacamoleUser map(ResultSet rs) throws SQLException {
        GuacamoleUser u = new GuacamoleUser();
        u.setEntityId(rs.getLong("entity_id"));
        u.setUserId(rs.getLong("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setPasswordSalt(rs.getString("password_salt"));
        u.setDisabled(rs.getBoolean("disabled"));
        u.setExpired(rs.getBoolean("expired"));
        Timestamp aws = rs.getTimestamp("access_window_start");
        if (aws != null) u.setAccessWindowStart(aws.toLocalDateTime());
        Timestamp awe = rs.getTimestamp("access_window_end");
        if (awe != null) u.setAccessWindowEnd(awe.toLocalDateTime());
        Timestamp vf = rs.getTimestamp("valid_from");
        if (vf != null) u.setValidFrom(vf.toLocalDateTime());
        Timestamp vu = rs.getTimestamp("valid_until");
        if (vu != null) u.setValidUntil(vu.toLocalDateTime());
        u.setTimezone(rs.getString("timezone"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email_address"));
        u.setOrganization(rs.getString("organization"));
        return u;
    }
}
