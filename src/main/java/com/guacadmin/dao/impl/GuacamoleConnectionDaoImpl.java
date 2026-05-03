package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.GuacamoleConnectionDao;
import com.guacadmin.model.GuacamoleConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GuacamoleConnectionDaoImpl implements GuacamoleConnectionDao {

    private static final Logger log = LoggerFactory.getLogger(GuacamoleConnectionDaoImpl.class);
    private static final String BASE_SELECT =
        "SELECT connection_id, connection_name, protocol, parent_id, " +
        "max_connections, max_connections_per_user, proxy_port AS concurrency_limit " +
        "FROM guacamole_connection ";

    @Override
    public List<GuacamoleConnection> findAll(int page, int pageSize) {
        String sql = BASE_SELECT + "ORDER BY connection_name LIMIT ? OFFSET ?";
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
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM guacamole_connection")) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Optional<GuacamoleConnection> findById(Long connectionId) {
        String sql = BASE_SELECT + "WHERE connection_id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, connectionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnection> findTopByUsageCount(int limit) {
        String sql = "SELECT c.connection_id, c.connection_name, c.protocol, c.parent_id, " +
            "c.max_connections, c.max_connections_per_user, c.proxy_port AS concurrency_limit, " +
            "COUNT(h.history_id) AS usage_count " +
            "FROM guacamole_connection c " +
            "LEFT JOIN guacamole_connection_history h ON c.connection_id = h.connection_id " +
            "GROUP BY c.connection_id ORDER BY usage_count DESC LIMIT ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public List<GuacamoleConnection> findByProtocol(String protocol) {
        String sql = BASE_SELECT + "WHERE protocol = ? ORDER BY connection_name";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, protocol);
            return mapResults(ps.executeQuery());
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private List<GuacamoleConnection> mapResults(ResultSet rs) throws SQLException {
        List<GuacamoleConnection> list = new ArrayList<>();
        while (rs.next()) list.add(map(rs));
        return list;
    }

    private GuacamoleConnection map(ResultSet rs) throws SQLException {
        GuacamoleConnection conn = new GuacamoleConnection();
        conn.setConnectionId(rs.getLong("connection_id"));
        conn.setConnectionName(rs.getString("connection_name"));
        conn.setProtocol(rs.getString("protocol"));
        long parentId = rs.getLong("parent_id");
        if (!rs.wasNull()) conn.setParentId(parentId);
        int maxConn = rs.getInt("max_connections");
        if (!rs.wasNull()) conn.setMaxConnections(maxConn);
        int maxPerUser = rs.getInt("max_connections_per_user");
        if (!rs.wasNull()) conn.setMaxConnectionsPerUser(maxPerUser);
        return conn;
    }
}
