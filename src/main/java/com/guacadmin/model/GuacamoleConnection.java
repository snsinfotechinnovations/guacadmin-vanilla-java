package com.guacadmin.model;

import java.time.LocalDateTime;

// ============================================================
//  GuacamoleConnection - maps to guacamole_connection
// ============================================================
public class GuacamoleConnection {
    private Long connectionId;
    private String connectionName;
    private String protocol;
    private Long parentId;
    private Integer maxConnections;
    private Integer maxConnectionsPerUser;
    private Integer concurrencyLimit;
    private LocalDateTime createdAt;

    public GuacamoleConnection() {}

    public Long getConnectionId() { return connectionId; }
    public void setConnectionId(Long connectionId) { this.connectionId = connectionId; }
    public String getConnectionName() { return connectionName; }
    public void setConnectionName(String connectionName) { this.connectionName = connectionName; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getMaxConnections() { return maxConnections; }
    public void setMaxConnections(Integer maxConnections) { this.maxConnections = maxConnections; }
    public Integer getMaxConnectionsPerUser() { return maxConnectionsPerUser; }
    public void setMaxConnectionsPerUser(Integer maxConnectionsPerUser) { this.maxConnectionsPerUser = maxConnectionsPerUser; }
    public Integer getConcurrencyLimit() { return concurrencyLimit; }
    public void setConcurrencyLimit(Integer concurrencyLimit) { this.concurrencyLimit = concurrencyLimit; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
