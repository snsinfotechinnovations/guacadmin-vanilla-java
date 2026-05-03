package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportServlet extends HttpServlet {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String pathInfo = req.getPathInfo();
            ReportService reportService = ServiceLocator.get(ReportService.class);

            if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/sessions/active")) {
                req.setAttribute("activeSessions", reportService.getActiveSessions());
                req.getRequestDispatcher("/WEB-INF/views/reports/active-sessions.jsp").forward(req, res);

            } else if (pathInfo.equals("/sessions/historical")) {
                LocalDateTime from = parseDate(req.getParameter("from"), LocalDateTime.now().minusDays(7));
                LocalDateTime to = parseDate(req.getParameter("to"), LocalDateTime.now());
                int page = parseIntParam(req.getParameter("page"), 1);
                int pageSize = 25;
                req.setAttribute("sessions", reportService.getHistoricalSessions(from, to, page, pageSize));
                req.setAttribute("total", reportService.countHistoricalSessions(from, to));
                req.setAttribute("from", from);
                req.setAttribute("to", to);
                req.setAttribute("page", page);
                req.setAttribute("pageSize", pageSize);
                req.getRequestDispatcher("/WEB-INF/views/reports/historical-sessions.jsp").forward(req, res);

            } else if (pathInfo.equals("/sessions/concurrent")) {
                req.setAttribute("concurrentSessions", reportService.getConcurrentSessions(LocalDateTime.now()));
                req.getRequestDispatcher("/WEB-INF/views/reports/concurrent-sessions.jsp").forward(req, res);

            } else if (pathInfo.equals("/users/top")) {
                req.setAttribute("topUsers", reportService.getTopUsers(20));
                req.getRequestDispatcher("/WEB-INF/views/reports/top-users.jsp").forward(req, res);

            } else if (pathInfo.equals("/connections/top")) {
                req.setAttribute("topConnections", reportService.getTopConnections(20));
                req.getRequestDispatcher("/WEB-INF/views/reports/top-connections.jsp").forward(req, res);

            } else if (pathInfo.equals("/security/after-hours")) {
                req.setAttribute("afterHoursSessions", reportService.getAfterHoursAccess());
                req.getRequestDispatcher("/WEB-INF/views/reports/after-hours.jsp").forward(req, res);

            } else if (pathInfo.equals("/security/suspicious")) {
                AuditService auditService = ServiceLocator.get(AuditService.class);
                req.setAttribute("suspiciousUsers", reportService.getSuspiciousUsers());
                req.setAttribute("failedLogins", auditService.getFailedLogins(100));
                req.setAttribute("suspiciousActivity", auditService.getSuspiciousActivity(50));
                req.getRequestDispatcher("/WEB-INF/views/reports/suspicious.jsp").forward(req, res);

            } else if (pathInfo.equals("/remote-hosts")) {
                req.setAttribute("remoteHosts", reportService.getRemoteHostReport(200));
                req.getRequestDispatcher("/WEB-INF/views/reports/remote-hosts.jsp").forward(req, res);

            } else {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    private LocalDateTime parseDate(String value, LocalDateTime defaultVal) {
        try {
            return (value != null && !value.isBlank()) ? LocalDateTime.parse(value, FMT) : defaultVal;
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private int parseIntParam(String val, int defaultValue) {
        try { return val != null ? Integer.parseInt(val) : defaultValue; }
        catch (NumberFormatException e) { return defaultValue; }
    }
}
