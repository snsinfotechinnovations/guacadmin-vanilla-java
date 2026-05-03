-- use guacamole_db_claude;


-- ============================================================

--  Guacamole Admin Platform – Database Schema
--  Compatible with: MySQL 8.0+ / MariaDB 10.6+
--
--  NOTE: This file creates ONLY the admin platform tables.
--  The Apache Guacamole tables (guacamole_user, guacamole_connection,
--  guacamole_connection_history, etc.) are assumed to already exist
--  from the official Guacamole MySQL schema.
--
--  Reference: https://raw.githubusercontent.com/apache/guacamole-client/
--             master/extensions/guacamole-auth-jdbc/modules/
--             guacamole-auth-jdbc-mysql/schema/001-create-schema.sql
-- ============================================================

-- Use the same database as Guacamole
-- CREATE DATABASE IF NOT EXISTS guacamole_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE guacamole_db;

-- ============================================================
--  Admin Platform Users
-- ============================================================
CREATE TABLE IF NOT EXISTS app_user (
    id                          BIGINT          NOT NULL AUTO_INCREMENT,
    username                    VARCHAR(128)    NOT NULL,
    email                       VARCHAR(256)    NOT NULL,
    password_hash               VARCHAR(256)    NOT NULL,
    role                        ENUM('ADMIN','AUDITOR','USER') NOT NULL DEFAULT 'USER',
    enabled                     TINYINT(1)      NOT NULL DEFAULT 1,
    account_locked              TINYINT(1)      NOT NULL DEFAULT 0,
    failed_login_attempts       INT             NOT NULL DEFAULT 0,
    locked_until                DATETIME        NULL,
    last_login                  DATETIME        NULL,
    password_reset_token        VARCHAR(256)    NULL,
    password_reset_token_expiry DATETIME        NULL,
    guacamole_user_id           BIGINT          NULL COMMENT 'FK to guacamole_entity.entity_id',
    created_at                  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uq_app_user_username (username),
    UNIQUE KEY uq_app_user_email    (email),
    INDEX idx_app_user_reset_token  (password_reset_token),
    INDEX idx_app_user_role         (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
--  Audit Log – dual-stream (this table is stream #1)
-- ============================================================
CREATE TABLE IF NOT EXISTS admin_audit_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    admin_id        BIGINT          NULL COMMENT 'app_user.id; NULL for anonymous/system',
    admin_username  VARCHAR(128)    NOT NULL,
    action          VARCHAR(64)     NOT NULL COMMENT 'AuditLog.ActionType enum value',
    target          VARCHAR(512)    NULL     COMMENT 'Username, path, or resource affected',
    ip_address      VARCHAR(45)     NULL     COMMENT 'IPv4 or IPv6',
    user_agent      VARCHAR(512)    NULL,
    details         TEXT            NULL,
    timestamp       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_audit_admin_id  (admin_id),
    INDEX idx_audit_action    (action),
    INDEX idx_audit_timestamp (timestamp),
    INDEX idx_audit_ip        (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
--  Default admin user  (password: Admin@12345 – CHANGE IN PROD)
--  BCrypt cost-12 hash for "Admin@12345"
-- ============================================================
INSERT IGNORE INTO app_user (username, email, password_hash, role, enabled)
VALUES (
    'admin',
    'admin@guacadmin.local',
    '$2a$12$samplehashreplacewithrealhash00000000000000000000000000',
    'ADMIN',
    1
);

-- ============================================================
--  Useful views over the Guacamole schema
-- ============================================================

-- Active sessions view
CREATE OR REPLACE VIEW v_active_sessions AS
SELECT
    h.history_id,
    h.connection_id,
    c.connection_name,
    c.protocol,
    h.user_id        AS user_entity_id,
    e.name           AS username,
    h.start_date,
    h.remote_host
FROM guacamole_connection_history h
JOIN guacamole_connection c  ON h.connection_id = c.connection_id
JOIN guacamole_entity     e  ON h.user_id       = e.entity_id
WHERE h.end_date IS NULL;

-- Session stats per user
CREATE OR REPLACE VIEW v_user_session_stats AS
SELECT
    e.name                          AS username,
    COUNT(h.history_id)             AS total_sessions,
    AVG(TIMESTAMPDIFF(SECOND, h.start_date, h.end_date)) AS avg_duration_sec,
    SUM(TIMESTAMPDIFF(SECOND, h.start_date, h.end_date)) AS total_duration_sec,
    MAX(h.start_date)               AS last_session
FROM guacamole_connection_history h
JOIN guacamole_entity e ON h.user_id = e.entity_id
WHERE h.end_date IS NOT NULL
GROUP BY e.entity_id, e.name;

-- Session stats per connection
CREATE OR REPLACE VIEW v_connection_stats AS
SELECT
    c.connection_id,
    c.connection_name,
    c.protocol,
    COUNT(h.history_id)             AS total_sessions,
    AVG(TIMESTAMPDIFF(SECOND, h.start_date, h.end_date)) AS avg_duration_sec,
    SUM(TIMESTAMPDIFF(SECOND, h.start_date, h.end_date)) AS total_duration_sec
FROM guacamole_connection c
LEFT JOIN guacamole_connection_history h ON c.connection_id = h.connection_id
WHERE h.end_date IS NOT NULL OR h.history_id IS NULL
GROUP BY c.connection_id, c.connection_name, c.protocol;

-- After-hours access (outside 08:00–18:00)
CREATE OR REPLACE VIEW v_after_hours_access AS
SELECT
    h.history_id,
    e.name    AS username,
    c.connection_name,
    h.start_date,
    h.remote_host,
    HOUR(h.start_date) AS hour_of_day
FROM guacamole_connection_history h
JOIN guacamole_connection c ON h.connection_id = c.connection_id
JOIN guacamole_entity     e ON h.user_id       = e.entity_id
WHERE HOUR(h.start_date) < 8 OR HOUR(h.start_date) >= 18;