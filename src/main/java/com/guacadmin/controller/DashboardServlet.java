package com.guacadmin.controller;

import com.guacadmin.config.ServiceLocator;
import com.guacadmin.exception.GlobalExceptionHandler;
import com.guacadmin.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            ReportService reportService = ServiceLocator.get(ReportService.class);
            Map<String, Object> summary = reportService.getDashboardSummary();
            req.setAttribute("summary", summary);
            req.setAttribute("activeSessions", reportService.getActiveSessions());
            req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, res);
        } catch (Exception e) {
            GlobalExceptionHandler.handle(e, req, res);
        }
    }
}
