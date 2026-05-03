package com.guacadmin.model;

import java.time.LocalDateTime;

// ============================================================
//  GuacamoleUser  - maps to guacamole_user + guacamole_entity
// ============================================================
public class GuacamoleUser {
    private Long entityId;
    private Long userId;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private boolean disabled;
    private boolean expired;
    private LocalDateTime accessWindowStart;
    private LocalDateTime accessWindowEnd;
    private LocalDateTime validFrom;
    private LocalDateTime validUntil;
    private String timezone;
    private String fullName;
    private String email;
    private String organization;

    public GuacamoleUser() {}

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPasswordSalt() { return passwordSalt; }
    public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
    public boolean isDisabled() { return disabled; }
    public void setDisabled(boolean disabled) { this.disabled = disabled; }
    public boolean isExpired() { return expired; }
    public void setExpired(boolean expired) { this.expired = expired; }
    public LocalDateTime getAccessWindowStart() { return accessWindowStart; }
    public void setAccessWindowStart(LocalDateTime accessWindowStart) { this.accessWindowStart = accessWindowStart; }
    public LocalDateTime getAccessWindowEnd() { return accessWindowEnd; }
    public void setAccessWindowEnd(LocalDateTime accessWindowEnd) { this.accessWindowEnd = accessWindowEnd; }
    public LocalDateTime getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDateTime validFrom) { this.validFrom = validFrom; }
    public LocalDateTime getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDateTime validUntil) { this.validUntil = validUntil; }
    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
}
