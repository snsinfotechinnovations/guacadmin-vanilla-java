package com.guacadmin.service.impl;

import com.guacadmin.config.AppConfig;
import com.guacadmin.dao.AuditLogDao;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Dual-stream audit logging:
 * 1. Persists to admin_audit_log table via DAO
 * 2. Emits structured JSON-compatible log lines via SLF4J (ELK-ready)
 */
public class AuditServiceImpl implements AuditService {

    // Dedicated audit logger - mapped to audit appender in logback.xml
    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");
    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditLogDao auditLogDao;
    private final AppConfig config;

    public AuditServiceImpl(AuditLogDao auditLogDao, AppConfig config) {
        this.auditLogDao = auditLogDao;
        this.config = config;
    }

    @Override
    public void log(Long adminId, String adminUsername, AuditLog.ActionType action,
                    String target, String ipAddress, String userAgent, String details) {
        // 1. DB log
        AuditLog entry = new AuditLog();
        entry.setAdminId(adminId);
        entry.setAdminUsername(adminUsername != null ? adminUsername : "ANONYMOUS");
        entry.setAction(action);
        entry.setTarget(target);
        entry.setIpAddress(ipAddress);
        entry.setUserAgent(userAgent);
        entry.setDetails(details);
        entry.setTimestamp(LocalDateTime.now());

        try {
            auditLogDao.save(entry);
        } catch (Exception e) {
            log.error("Failed to persist audit log to DB", e);
        }

        // 2. Structured file log (ELK-compatible JSON fields via MDC pattern in logback.xml)
        auditLogger.info("AUDIT | action={} | user={} | target={} | ip={} | details={}",
            action, adminUsername, target, ipAddress, details);
    }

    @Override
    public List<AuditLog> getAll(int page, int pageSize) {
        return auditLogDao.findAll(page, pageSize);
    }

    @Override
    public int countAll() {
        return auditLogDao.countAll();
    }

    @Override
    public List<AuditLog> getByDateRange(LocalDateTime from, LocalDateTime to, int page, int pageSize) {
        return auditLogDao.findByDateRange(from, to, page, pageSize);
    }

    @Override
    public List<AuditLog> getFailedLogins(int limit) {
        return auditLogDao.findFailedLogins(limit);
    }

    @Override
    public List<AuditLog> getSuspiciousActivity(int limit) {
        return auditLogDao.findSuspiciousActivity(limit);
    }
}
