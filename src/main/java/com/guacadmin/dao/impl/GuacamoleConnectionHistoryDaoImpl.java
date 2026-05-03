package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.GuacamoleConnectionHistoryDao;
import com.guacadmin.model.GuacamoleConnectionHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GuacamoleConnectionHistoryDaoImpl implements GuacamoleConnectionHistoryDao {

    private static final Logger log = LoggerFactory.getLogger(GuacamoleConnectionHistoryDaoImpl.class);

    private static final String BASE_SELECT =
        "SELECT h.history_id, h.connection_id, c.connection_name, c.protocol, " +
        "h.user_id AS user_entity_id, e.name AS username, " +
        "h.start_date, h.end_date, h.remote_host " +
        "FROM guacamole_connection_history h " +
        "LEFT JOIN guacamole_connection c ON h.connection_id = c.connection_id " +
        "LEFT JOIN guacamole_entity e ON h.user_id = e.entity_id ";

    @Override
    public List<GuacamoleConnectionHistory> findActiveSessions() {
        String sql = BASE_SELECT + "WHERE h.end_date IS NULL ORDER BY h.start_date DESC";
        return executeQuery(sql);
    }

    @Override
    public List<GuacamoleConnectionHistory> findHistorical(LocalDateTime from, LocalDateTime to, int page, int pageSize) {
        String sql = BASE_SELECT +
            "WHERE h.start_date BETWEEN ? AND ? ORDER BY h.start_date DESC LIMIT ? OFFSET ?";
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
    public int countHistorical(LocalDateTime from, LocalDateTime to) {
        String sql = "SELECT COUNT(*) FROM guacamole_connection_history WHERE start_date BETWEEN ? AND ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from));
            ps.setTimestamp(2, Timestamp.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnectionHistory> findByUsername(String username, int limit) {
        String sql = BASE_SELECT + "WHERE e.name = ? ORDER BY h.start_date DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnectionHistory> findConcurrentSessions(LocalDateTime at) {
        String sql = BASE_SELECT +
            "WHERE h.start_date <= ? AND (h.end_date IS NULL OR h.end_date >= ?) ORDER BY h.start_date DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(at));
            ps.setTimestamp(2, Timestamp.valueOf(at));
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public double getAverageSessionDurationSeconds(Long connectionId) {
        String sql = "SELECT AVG(TIMESTAMPDIFF(SECOND, start_date, end_date)) " +
                     "FROM guacamole_connection_history WHERE connection_id=? AND end_date IS NOT NULL";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, connectionId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getDouble(1) : 0.0; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public long getTotalUsageSeconds(Long connectionId) {
        String sql = "SELECT SUM(TIMESTAMPDIFF(SECOND, start_date, end_date)) " +
                     "FROM guacamole_connection_history WHERE connection_id=? AND end_date IS NOT NULL";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, connectionId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : 0L; }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnectionHistory> findAfterHoursAccess(int businessStart, int businessEnd) {
        String sql = BASE_SELECT +
            "WHERE (HOUR(h.start_date) < ? OR HOUR(h.start_date) >= ?) " +
            "ORDER BY h.start_date DESC LIMIT 500";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, businessStart);
            ps.setInt(2, businessEnd);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnectionHistory> findRecentByRemoteHost(int limit) {
        String sql = BASE_SELECT +
            "WHERE h.remote_host IS NOT NULL ORDER BY h.start_date DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<String> findSuspiciousUsers(int sessionCountThreshold, int windowMinutes) {
        // Users with more sessions than threshold in any rolling window
        String sql = "SELECT DISTINCT e.name " +
            "FROM guacamole_connection_history h " +
            "LEFT JOIN guacamole_entity e ON h.user_id = e.entity_id " +
            "WHERE h.start_date >= DATE_SUB(NOW(), INTERVAL ? MINUTE) " +
            "GROUP BY h.user_id HAVING COUNT(*) >= ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, windowMinutes);
            ps.setInt(2, sessionCountThreshold);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> users = new ArrayList<>();
                while (rs.next()) users.add(rs.getString(1));
                return users;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<GuacamoleConnectionHistory> executeQuery(String sql) {
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return mapResults(rs);
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<GuacamoleConnectionHistory> mapResults(ResultSet rs) throws SQLException {
        List<GuacamoleConnectionHistory> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    private GuacamoleConnectionHistory map(ResultSet rs) throws SQLException {
        GuacamoleConnectionHistory h = new GuacamoleConnectionHistory();
        h.setHistoryId(rs.getLong("history_id"));
        h.setConnectionId(rs.getLong("connection_id"));
        h.setConnectionName(rs.getString("connection_name"));
        h.setProtocol(rs.getString("protocol"));
        h.setUserEntityId(rs.getLong("user_entity_id"));
        h.setUsername(rs.getString("username"));
        Timestamp sd = rs.getTimestamp("start_date");
        if (sd != null) h.setStartDate(sd.toLocalDateTime());
        Timestamp ed = rs.getTimestamp("end_date");
        if (ed != null) h.setEndDate(ed.toLocalDateTime());
        h.setRemoteHost(rs.getString("remote_host"));
        return h;
    }
}
