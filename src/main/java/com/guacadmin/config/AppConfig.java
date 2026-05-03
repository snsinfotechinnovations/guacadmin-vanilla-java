package com.guacadmin.config;

import lombok.Getter;

/**
 * Typed holder for all application configuration values read from web.xml context-params.
 */
@Getter
public class AppConfig {

    private final String dbUrl;
    private final String dbUsername;
    private final String dbPassword;
    private final int dbPoolMaxSize;

    private final String smtpHost;
    private final int smtpPort;
    private final String mailUsername;
    private final String mailPassword;
    private final String mailFrom;

    private final String appBaseUrl;
    private final int maxFailedAttempts;
    private final int lockDurationMinutes;
    private final int sessionTimeoutSeconds;
    private final String allowedIpRanges;

    public AppConfig(String dbUrl, String dbUsername, String dbPassword, int dbPoolMaxSize,
                     String smtpHost, int smtpPort, String mailUsername, String mailPassword,
                     String mailFrom, String appBaseUrl, int maxFailedAttempts,
                     int lockDurationMinutes, int sessionTimeoutSeconds, String allowedIpRanges) {
        this.dbUrl = dbUrl;
        this.dbUsername = dbUsername;
        this.dbPassword = dbPassword;
        this.dbPoolMaxSize = dbPoolMaxSize;
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
        this.mailFrom = mailFrom;
        this.appBaseUrl = appBaseUrl;
        this.maxFailedAttempts = maxFailedAttempts;
        this.lockDurationMinutes = lockDurationMinutes;
        this.sessionTimeoutSeconds = sessionTimeoutSeconds;
        this.allowedIpRanges = allowedIpRanges;
    }
}
