package com.guacadmin.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ============================================================
//  GuacamoleConnectionHistory - maps to guacamole_connection_history
// ============================================================
public class GuacamoleConnectionHistory {
    private static final DateTimeFormatter DISPLAY_DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, HH:mm");
    private Long historyId;
    private Long connectionId;
    private String connectionName;
    private String protocol;
    private Long userEntityId;
    private String username;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String remoteHost;
    private String userAgent;

    public GuacamoleConnectionHistory() {}

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }
    public Long getConnectionId() { return connectionId; }
    public void setConnectionId(Long connectionId) { this.connectionId = connectionId; }
    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    public Long getUserEntityId() { return userEntityId; }
    public void setUserEntityId(Long userEntityId) { this.userEntityId = userEntityId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public String getStartDateFormatted() {
        return startDate == null ? "" : startDate.format(DISPLAY_DATE_FORMAT);
    }
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    public String getRemoteHost() { return remoteHost; }
    public void setRemoteHost(String remoteHost) { this.remoteHost = remoteHost; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    /** Duration in seconds; null if session still active */
    public Long getDurationSeconds() {
        if (startDate == null || endDate == null) return null;
        return java.time.Duration.between(startDate, endDate).getSeconds();
    }
}
