package com.guacadmin.service;

import com.guacadmin.model.GuacamoleConnectionHistory;
import com.guacadmin.model.GuacamoleUser;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ReportService {
    List<GuacamoleConnectionHistory> getActiveSessions();
    List<GuacamoleConnectionHistory> getHistoricalSessions(LocalDateTime from, LocalDateTime to, int page, int pageSize);
    int countHistoricalSessions(LocalDateTime from, LocalDateTime to);
    List<GuacamoleConnectionHistory> getConcurrentSessions(LocalDateTime at);
    List<GuacamoleUser> getTopUsers(int limit);
    List<Map<String, Object>> getTopConnections(int limit);
    List<GuacamoleConnectionHistory> getAfterHoursAccess();
    List<GuacamoleConnectionHistory> getRemoteHostReport(int limit);
    List<String> getSuspiciousUsers();
    Map<String, Object> getDashboardSummary();
}
