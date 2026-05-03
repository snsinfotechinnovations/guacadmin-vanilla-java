package com.guacadmin.service.impl;

import com.guacadmin.dao.*;
import com.guacadmin.model.*;
import com.guacadmin.service.ReportService;

import java.time.LocalDateTime;
import java.util.*;

public class ReportServiceImpl implements ReportService {

    private final GuacamoleConnectionHistoryDao historyDao;
    private final GuacamoleConnectionDao connectionDao;
    private final GuacamoleUserDao guacUserDao;
    private final AppUserDao appUserDao;

    private static final int BUSINESS_START_HOUR = 8;
    private static final int BUSINESS_END_HOUR = 18;
    private static final int SUSPICIOUS_SESSION_THRESHOLD = 20;
    private static final int SUSPICIOUS_WINDOW_MINUTES = 60;

    public ReportServiceImpl(GuacamoleConnectionHistoryDao historyDao,
                              GuacamoleConnectionDao connectionDao,
                              GuacamoleUserDao guacUserDao,
                              AppUserDao appUserDao) {
        this.historyDao = historyDao;
        this.connectionDao = connectionDao;
        this.guacUserDao = guacUserDao;
        this.appUserDao = appUserDao;
    }

    @Override
    public List<GuacamoleConnectionHistory> getActiveSessions() {
        return historyDao.findActiveSessions();
    }

    @Override
    public List<GuacamoleConnectionHistory> getHistoricalSessions(LocalDateTime from, LocalDateTime to, int page, int pageSize) {
        return historyDao.findHistorical(from, to, page, pageSize);
    }

    @Override
    public int countHistoricalSessions(LocalDateTime from, LocalDateTime to) {
        return historyDao.countHistorical(from, to);
    }

    @Override
    public List<GuacamoleConnectionHistory> getConcurrentSessions(LocalDateTime at) {
        return historyDao.findConcurrentSessions(at != null ? at : LocalDateTime.now());
    }

    @Override
    public List<GuacamoleUser> getTopUsers(int limit) {
        return guacUserDao.findTopUsersBySessionCount(limit);
    }

    @Override
    public List<Map<String, Object>> getTopConnections(int limit) {
        List<GuacamoleConnection> connections = connectionDao.findTopByUsageCount(limit);
        List<Map<String, Object>> result = new ArrayList<>();
        for (GuacamoleConnection conn : connections) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("connectionId", conn.getConnectionId());
            row.put("name", conn.getConnectionName());
            row.put("protocol", conn.getProtocol());
            row.put("avgDurationSeconds", historyDao.getAverageSessionDurationSeconds(conn.getConnectionId()));
            row.put("totalUsageSeconds", historyDao.getTotalUsageSeconds(conn.getConnectionId()));
            result.add(row);
        }
        return result;
    }

    @Override
    public List<GuacamoleConnectionHistory> getAfterHoursAccess() {
        return historyDao.findAfterHoursAccess(BUSINESS_START_HOUR, BUSINESS_END_HOUR);
    }

    @Override
    public List<GuacamoleConnectionHistory> getRemoteHostReport(int limit) {
        return historyDao.findRecentByRemoteHost(limit);
    }

    @Override
    public List<String> getSuspiciousUsers() {
        return historyDao.findSuspiciousUsers(SUSPICIOUS_SESSION_THRESHOLD, SUSPICIOUS_WINDOW_MINUTES);
    }

    @Override
    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("activeSessions", historyDao.findActiveSessions().size());
        summary.put("totalGuacamoleUsers", guacUserDao.countAll());
        summary.put("totalAdminUsers", appUserDao.countAll());
        summary.put("totalConnections", connectionDao.countAll());
        LocalDateTime last24h = LocalDateTime.now().minusHours(24);
        summary.put("sessionsLast24h", historyDao.countHistorical(last24h, LocalDateTime.now()));
        summary.put("afterHoursCount", historyDao.findAfterHoursAccess(BUSINESS_START_HOUR, BUSINESS_END_HOUR).size());
        summary.put("suspiciousUserCount", historyDao.findSuspiciousUsers(SUSPICIOUS_SESSION_THRESHOLD, SUSPICIOUS_WINDOW_MINUTES).size());
        return summary;
    }
}
