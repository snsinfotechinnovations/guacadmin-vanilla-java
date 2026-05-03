package com.guacadmin.service;

import com.guacadmin.model.AuditLog;
import java.time.LocalDateTime;
import java.util.List;

public interface AuditService {
    void log(Long adminId, String adminUsername, AuditLog.ActionType action,
             String target, String ipAddress, String userAgent, String details);
    List<AuditLog> getAll(int page, int pageSize);
    int countAll();
    List<AuditLog> getByDateRange(LocalDateTime from, LocalDateTime to, int page, int pageSize);
    List<AuditLog> getFailedLogins(int limit);
    List<AuditLog> getSuspiciousActivity(int limit);
}
