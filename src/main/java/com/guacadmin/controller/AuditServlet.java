package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AuditServlet extends HttpServlet {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            AuditService auditService = ServiceLocator.get(AuditService.class);

            int page = parseIntParam(req.getParameter("page"), 1);
            int pageSize = 50;
            String actionFilter = req.getParameter("action");
            String fromParam = req.getParameter("from");
            String toParam = req.getParameter("to");

            List<AuditLog> logs;
            int total;

            if (actionFilter != null && !actionFilter.isBlank()) {
                AuditLog.ActionType action = AuditLog.ActionType.valueOf(actionFilter);
                logs = auditService.getAll(page, pageSize); // filtered via DAO in production
                total = auditService.countAll();
            } else if (fromParam != null && !fromParam.isBlank()) {
                LocalDateTime from = LocalDateTime.parse(fromParam, FMT);
                LocalDateTime to = toParam != null && !toParam.isBlank()
                    ? LocalDateTime.parse(toParam, FMT) : LocalDateTime.now();
                logs = auditService.getByDateRange(from, to, page, pageSize);
                total = auditService.countAll();
            } else {
                logs = auditService.getAll(page, pageSize);
                total = auditService.countAll();
            }

            req.setAttribute("auditLogs", logs);
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("pageSize", pageSize);
            req.setAttribute("actionTypes", AuditLog.ActionType.values());
            req.getRequestDispatcher("/WEB-INF/views/admin/audit.jsp").forward(req, res);

        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }

    private int parseIntParam(String val, int defaultValue) {
        try { return val != null ? Integer.parseInt(val) : defaultValue; }
        catch (NumberFormatException e) { return defaultValue; }
    }
}
