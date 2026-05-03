package com.guacadmin.dao;

import com.guacadmin.model.GuacamoleConnectionHistory;
import java.time.LocalDateTime;
import java.util.List;

public interface GuacamoleConnectionHistoryDao {
    List<GuacamoleConnectionHistory> findActiveSessions();
    List<GuacamoleConnectionHistory> findHistorical(LocalDateTime from, LocalDateTime to, int page, int pageSize);
    int countHistorical(LocalDateTime from, LocalDateTime to);
    List<GuacamoleConnectionHistory> findByUsername(String username, int limit);
    List<GuacamoleConnectionHistory> findConcurrentSessions(LocalDateTime at);
    double getAverageSessionDurationSeconds(Long connectionId);
    long getTotalUsageSeconds(Long connectionId);
    List<GuacamoleConnectionHistory> findAfterHoursAccess(int businessStartHour, int businessEndHour);
    List<GuacamoleConnectionHistory> findRecentByRemoteHost(int limit);
    /** Detect users with many short sessions in a short window (brute-force proxy) */
    List<String> findSuspiciousUsers(int sessionCountThreshold, int windowMinutes);
}
