package com.guacadmin.dao;

import com.guacadmin.model.AuditLog;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogDao {
    void save(AuditLog log);
    List<AuditLog> findAll(int page, int pageSize);
    int countAll();
    List<AuditLog> findByAdminId(Long adminId, int page, int pageSize);
    List<AuditLog> findByAction(AuditLog.ActionType action, int page, int pageSize);
    List<AuditLog> findByDateRange(LocalDateTime from, LocalDateTime to, int page, int pageSize);
    List<AuditLog> findFailedLogins(int limit);
    List<AuditLog> findSuspiciousActivity(int limit);
}
