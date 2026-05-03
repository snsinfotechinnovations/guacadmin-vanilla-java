package com.guacadmin.dao.impl;

import com.guacadmin.config.DatabaseConfig;
import com.guacadmin.dao.AppUserDao;
import com.guacadmin.model.AppUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppUserDaoImpl implements AppUserDao {

    private static final Logger log = LoggerFactory.getLogger(AppUserDaoImpl.class);

    private static final String SELECT_BASE =
        "SELECT id, username, email, password_hash, role, enabled, account_locked, " +
        "failed_login_attempts, locked_until, last_login, password_reset_token, " +
        "password_reset_token_expiry, guacamole_user_id, created_at, updated_at FROM app_user";

    @Override
    public Optional<AppUser> findById(Long id) {
        String sql = SELECT_BASE + " WHERE id = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("findById failed for id={}", id, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<AppUser> findByUsername(String username) {
        String sql = SELECT_BASE + " WHERE username = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("findByUsername failed for username={}", username, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<AppUser> findByEmail(String email) {
        String sql = SELECT_BASE + " WHERE email = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("findByEmail failed", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<AppUser> findByPasswordResetToken(String token) {
        String sql = SELECT_BASE + " WHERE password_reset_token = ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("findByPasswordResetToken failed", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<AppUser> findAll(int page, int pageSize) {
        String sql = SELECT_BASE + " ORDER BY created_at DESC LIMIT ? OFFSET ?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
            try (ResultSet rs = ps.executeQuery()) {
                List<AppUser> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            log.error("findAll failed", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM app_user";
        try (Connection c = DatabaseConfig.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            log.error("countAll failed", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public AppUser save(AppUser user) {
        String sql = "INSERT INTO app_user (username, email, password_hash, role, enabled, " +
                     "account_locked, failed_login_attempts, guacamole_user_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setBoolean(5, user.isEnabled());
            ps.setBoolean(6, user.isAccountLocked());
            ps.setInt(7, user.getFailedLoginAttempts());
            if (user.getGuacamoleUserId() != null) {
                ps.setLong(8, user.getGuacamoleUserId());
            } else {
                ps.setNull(8, Types.BIGINT);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) user.setId(keys.getLong(1));
            }
            return user;
        } catch (SQLException e) {
            log.error("save failed for username={}", user.getUsername(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(AppUser user) {
        String sql = "UPDATE app_user SET email=?, password_hash=?, role=?, enabled=?, " +
                     "account_locked=?, failed_login_attempts=?, locked_until=?, " +
                     "password_reset_token=?, password_reset_token_expiry=?, " +
                     "guacamole_user_id=?, updated_at=NOW() WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getRole().name());
            ps.setBoolean(4, user.isEnabled());
            ps.setBoolean(5, user.isAccountLocked());
            ps.setInt(6, user.getFailedLoginAttempts());
            ps.setTimestamp(7, user.getLockedUntil() != null ? Timestamp.valueOf(user.getLockedUntil()) : null);
            ps.setString(8, user.getPasswordResetToken());
            ps.setTimestamp(9, user.getPasswordResetTokenExpiry() != null ? Timestamp.valueOf(user.getPasswordResetTokenExpiry()) : null);
            if (user.getGuacamoleUserId() != null) ps.setLong(10, user.getGuacamoleUserId());
            else ps.setNull(10, Types.BIGINT);
            ps.setLong(11, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("update failed for id={}", user.getId(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM app_user WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("delete failed for id={}", id, e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        String sql = "SELECT 1 FROM app_user WHERE username=? LIMIT 1";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean existsByEmail(String email) {
        String sql = "SELECT 1 FROM app_user WHERE email=? LIMIT 1";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void incrementFailedAttempts(Long id) {
        String sql = "UPDATE app_user SET failed_login_attempts = failed_login_attempts + 1 WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void resetFailedAttempts(Long id) {
        String sql = "UPDATE app_user SET failed_login_attempts=0, account_locked=false, locked_until=NULL WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void updateLastLogin(Long id) {
        String sql = "UPDATE app_user SET last_login=NOW() WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void lockAccount(Long id, LocalDateTime lockedUntil) {
        String sql = "UPDATE app_user SET account_locked=true, locked_until=? WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(lockedUntil));
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void unlockAccount(Long id) {
        String sql = "UPDATE app_user SET account_locked=false, locked_until=NULL, failed_login_attempts=0 WHERE id=?";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private AppUser map(ResultSet rs) throws SQLException {
        AppUser u = new AppUser();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(AppUser.Role.valueOf(rs.getString("role")));
        u.setEnabled(rs.getBoolean("enabled"));
        u.setAccountLocked(rs.getBoolean("account_locked"));
        u.setFailedLoginAttempts(rs.getInt("failed_login_attempts"));
        Timestamp lu = rs.getTimestamp("locked_until");
        if (lu != null) u.setLockedUntil(lu.toLocalDateTime());
        Timestamp ll = rs.getTimestamp("last_login");
        if (ll != null) u.setLastLogin(ll.toLocalDateTime());
        u.setPasswordResetToken(rs.getString("password_reset_token"));
        Timestamp expiry = rs.getTimestamp("password_reset_token_expiry");
        if (expiry != null) u.setPasswordResetTokenExpiry(expiry.toLocalDateTime());
        long guacId = rs.getLong("guacamole_user_id");
        if (!rs.wasNull()) u.setGuacamoleUserId(guacId);
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) u.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) u.setUpdatedAt(ua.toLocalDateTime());
        return u;
    }
}
