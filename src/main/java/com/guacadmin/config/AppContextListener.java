package com.guacadmin.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application lifecycle listener.
 * Reads config from web.xml context-params, initializes HikariCP pool and ServiceLocator.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("=== Guacamole Admin Platform starting up ===");
        ServletContext ctx = sce.getServletContext();

        try {
            AppConfig appConfig = buildConfig(ctx);

            // Init connection pool
            DatabaseConfig.init(
                appConfig.getDbUrl(),
                appConfig.getDbUsername(),
                appConfig.getDbPassword(),
                appConfig.getDbPoolMaxSize()
            );

            // Wire all services and DAOs
            ServiceLocator.initialize(appConfig);

            // Store config for servlet access
            ctx.setAttribute("appConfig", appConfig);
            log.info("=== Application started successfully ===");

        } catch (Exception e) {
            log.error("FATAL: Application startup failed", e);
            throw new RuntimeException("Application startup failed", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("=== Guacamole Admin Platform shutting down ===");
        DatabaseConfig.shutdown();
    }

    private AppConfig buildConfig(ServletContext ctx) {
        return new AppConfig(
            resolveEnv(ctx.getInitParameter("db.url"), "DB_URL"),
            resolveEnv(ctx.getInitParameter("db.username"), "DB_USER"),
            resolveEnv(ctx.getInitParameter("db.password"), "DB_PASSWORD"),
            parseInt(ctx.getInitParameter("db.pool.maxSize"), 20),
            resolveEnv(ctx.getInitParameter("mail.smtp.host"), "SMTP_HOST"),
            parseInt(ctx.getInitParameter("mail.smtp.port"), 587),
            resolveEnv(ctx.getInitParameter("mail.username"), "MAIL_USER"),
            resolveEnv(ctx.getInitParameter("mail.password"), "MAIL_PASS"),
            "noreply@guacadmin.com",
            resolveEnv(ctx.getInitParameter("app.baseUrl"), "APP_BASE_URL"),
            parseInt(ctx.getInitParameter("auth.maxFailedAttempts"), 5),
            parseInt(ctx.getInitParameter("auth.lockDurationMinutes"), 30),
            parseInt(ctx.getInitParameter("auth.sessionTimeoutSeconds"), 1800),
            resolveEnv("0.0.0.0/0", "ALLOWED_IP_RANGES")
        );
    }

    private String resolveEnv(String contextValue, String envKey) {
        // Allow ${ENV_VAR:default} substitution pattern
        if (contextValue != null && contextValue.startsWith("${") && contextValue.contains(":")) {
            String envVar = contextValue.substring(2, contextValue.indexOf(':'));
            String defaultVal = contextValue.substring(contextValue.indexOf(':') + 1, contextValue.length() - 1);
            String envVal = System.getenv(envVar);
            return (envVal != null && !envVal.isBlank()) ? envVal : defaultVal;
        }
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal : contextValue;
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
