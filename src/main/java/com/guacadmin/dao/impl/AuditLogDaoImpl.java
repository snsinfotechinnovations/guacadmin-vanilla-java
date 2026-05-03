package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.AuditLogDao;
import com.guacadmin.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditLogDaoImpl implements AuditLogDao {

    private static final Logger log = LoggerFactory.getLogger(AuditLogDaoImpl.class);

    @Override
    public void save(AuditLog entry) {
        String sql = "INSERT INTO admin_audit_log (admin_id, admin_username, action, target, " +
                     "ip_address, user_agent, details, timestamp) VALUES (?,?,?,?,?,?,?,NOW())";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (entry.getAdminId() != null) ps.setLong(1, entry.getAdminId());
            else ps.setNull(1, Types.BIGINT);
            ps.setString(2, entry.getAdminUsername());
            ps.setString(3, entry.getAction().name());
            ps.setString(4, entry.getTarget());
            ps.setString(5, entry.getIpAddress());
            ps.setString(6, entry.getUserAgent());
            ps.setString(7, entry.getDetails());
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to save audit log entry: action={}", entry.getAction(), e);
        }
    }

    @Override
    public List<AuditLog> findAll(int page, int pageSize) {
        String sql = "SELECT * FROM admin_audit_log ORDER BY timestamp DESC LIMIT ? OFFSET ?";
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
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM admin_audit_log")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<AuditLog> findByAdminId(Long adminId, int page, int pageSize) {
        String sql = "SELECT * FROM admin_audit_log WHERE admin_id=? ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, adminId);
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<AuditLog> findByAction(AuditLog.ActionType action, int page, int pageSize) {
        String sql = "SELECT * FROM admin_audit_log WHERE action=? ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, action.name());
            ps.setInt(2, pageSize);
            ps.setInt(3, (page - 1) * pageSize);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<AuditLog> findByDateRange(LocalDateTime from, LocalDateTime to, int page, int pageSize) {
        String sql = "SELECT * FROM admin_audit_log WHERE timestamp BETWEEN ? AND ? ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from));
            ps.setTimestamp(2, Timestamp.valueOf(to));
            ps.setInt(3, pageSize);
            ps.setInt(4, (page - 1) * pageSize);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<AuditLog> findFailedLogins(int limit) {
        String sql = "SELECT * FROM admin_audit_log WHERE action='LOGIN_FAILURE' ORDER BY timestamp DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<AuditLog> findSuspiciousActivity(int limit) {
        String sql = "SELECT * FROM admin_audit_log WHERE action IN ('SUSPICIOUS_ACTIVITY','AFTER_HOURS_ACCESS') " +
                     "ORDER BY timestamp DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<AuditLog> mapResults(ResultSet rs) throws SQLException {
        List<AuditLog> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    private AuditLog map(ResultSet rs) throws SQLException {
        AuditLog a = new AuditLog();
        a.setId(rs.getLong("id"));
        long adminId = rs.getLong("admin_id");
        if (!rs.wasNull()) a.setAdminId(adminId);
        a.setAdminUsername(rs.getString("admin_username"));
        a.setAction(AuditLog.ActionType.valueOf(rs.getString("action")));
        a.setTarget(rs.getString("target"));
        a.setIpAddress(rs.getString("ip_address"));
        a.setUserAgent(rs.getString("user_agent"));
        a.setDetails(rs.getString("details"));
        Timestamp ts = rs.getTimestamp("timestamp");
        if (ts != null) a.setTimestamp(ts.toLocalDateTime());
        return a;
    }
}
