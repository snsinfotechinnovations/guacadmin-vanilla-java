package com.guacadmin.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * REST JSON API for dashboard charts and AJAX calls.
 * All endpoints return application/json.
 */
public class ApiReportServlet extends HttpServlet {

    private static final ObjectMapper mapper = new ObjectMapper()
        .registerModule(new JavaTimeModule());
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-cache");

        try {
            String pathInfo = req.getPathInfo();
            ReportService reportService = ServiceLocator.get(ReportService.class);

            Object data;
            if (pathInfo == null || pathInfo.equals("/dashboard")) {
                data = reportService.getDashboardSummary();

            } else if (pathInfo.equals("/sessions/active")) {
                data = reportService.getActiveSessions();

            } else if (pathInfo.equals("/sessions/historical")) {
                LocalDateTime from = parseDate(req.getParameter("from"), LocalDateTime.now().minusDays(7));
                LocalDateTime to = parseDate(req.getParameter("to"), LocalDateTime.now());
                int page = parseIntParam(req.getParameter("page"), 1);
                data = reportService.getHistoricalSessions(from, to, page, 50);

            } else if (pathInfo.equals("/users/top")) {
                int limit = parseIntParam(req.getParameter("limit"), 10);
                data = reportService.getTopUsers(limit);

            } else if (pathInfo.equals("/connections/top")) {
                int limit = parseIntParam(req.getParameter("limit"), 10);
                data = reportService.getTopConnections(limit);

            } else if (pathInfo.equals("/security/after-hours")) {
                data = reportService.getAfterHoursAccess();

            } else if (pathInfo.equals("/security/suspicious")) {
                data = reportService.getSuspiciousUsers();

            } else {
                res.setStatus(HttpServletResponse.SC_NOT_FOUND);
                mapper.writeValue(res.getWriter(), java.util.Map.of("error", "Unknown endpoint"));
                return;
            }

            mapper.writeValue(res.getWriter(), data);

        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    private LocalDateTime parseDate(String value, LocalDateTime defaultVal) {
        try {
            return (value != null && !value.isBlank()) ? LocalDateTime.parse(value, FMT) : defaultVal;
        } catch (Exception e) { return defaultVal; }
    }

    private int parseIntParam(String val, int defaultValue) {
        try { return val != null ? Integer.parseInt(val) : defaultValue; }
        catch (NumberFormatException e) { return defaultValue; }
    }
}
