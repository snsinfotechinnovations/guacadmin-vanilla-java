package com.guacadmin.model;

import java.time.LocalDateTime;

/**
 * Maps to admin_audit_log table.
 */
public class AuditLog {

    public enum ActionType {
        LOGIN_SUCCESS, LOGIN_FAILURE, LOGOUT,
        USER_CREATE, USER_UPDATE, USER_DELETE, USER_LOCK, USER_UNLOCK,
        PASSWORD_CHANGE, PASSWORD_RESET_REQUEST,
        CONNECTION_VIEW, CONNECTION_EDIT,
        REPORT_VIEW, AUDIT_VIEW,
        SUSPICIOUS_ACTIVITY, AFTER_HOURS_ACCESS
    }

    private Long id;
    private Long adminId;
    private String adminUsername;
    private ActionType action;
    private String target;
    private String ipAddress;
    private String userAgent;
    private String details;
    private LocalDateTime timestamp;

    public AuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }
    public String getAdminUsername() { return adminUsername; }
    public void setAdminUsername(String adminUsername) { this.adminUsername = adminUsername; }
    public ActionType getAction() { return action; }
    public void setAction(ActionType action) { this.action = action; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
