package com.guacadmin.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handler.
 * Call from servlet catch blocks to ensure no stack trace leaks to the client.
 */
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    private GlobalExceptionHandler() {}

    public static void handle(Exception ex, HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getServletPath();
        boolean isApi = path.startsWith("/api/");

        if (ex instanceof AppException) {
            log.warn("Application error at {}: {}", path, ex.getMessage());
            sendError(res, isApi, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage(), req);
        } else if (ex instanceof SecurityException) {
            log.warn("Security violation at {}: {}", path, ex.getMessage());
            sendError(res, isApi, HttpServletResponse.SC_FORBIDDEN, "Access denied", req);
        } else {
            // Unexpected system error - log full stack, never expose to client
            log.error("Unexpected error at {}", path, ex);
            sendError(res, isApi, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "An internal error occurred. Please contact support.", req);
        }
    }

    private static void sendError(HttpServletResponse res, boolean isApi,
                                   int status, String message, HttpServletRequest req) throws IOException {
        res.setStatus(status);
        if (isApi) {
            res.setContentType("application/json;charset=UTF-8");
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("success", false);
            body.put("status", status);
            body.put("message", message);
            mapper.writeValue(res.getWriter(), body);
        } else {
            req.setAttribute("errorMessage", message);
            req.setAttribute("errorStatus", status);
            try {
                req.getRequestDispatcher("/WEB-INF/views/error/500.jsp").forward(req, res);
            } catch (Exception ignored) {
                res.sendError(status, message);
            }
        }
    }
}
