package com.guacadmin.config;

import com.guacadmin.dao.*;
import com.guacadmin.dao.impl.*;
import com.guacadmin.service.*;
import com.guacadmin.service.impl.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Manual dependency injection / service locator.
 * Wires DAOs into Services and makes them available application-wide.
 * Initialized once by AppContextListener.
 */
public class ServiceLocator {

    private static final Logger log = LoggerFactory.getLogger(ServiceLocator.class);
    private static final Map<Class<?>, Object> registry = new HashMap<>();
    private static ServiceLocator instance;

    private ServiceLocator() {}

    public static void initialize(AppConfig appConfig) {
        if (instance != null) {
            log.warn("ServiceLocator already initialized.");
            return;
        }
        instance = new ServiceLocator();

        // --- DAOs ---
        AppUserDao appUserDao = new AppUserDaoImpl();
        AuditLogDao auditLogDao = new AuditLogDaoImpl();
        GuacamoleUserDao guacUserDao = new GuacamoleUserDaoImpl();
        GuacamoleConnectionDao guacConnectionDao = new GuacamoleConnectionDaoImpl();
        GuacamoleConnectionHistoryDao guacHistoryDao = new GuacamoleConnectionHistoryDaoImpl();
        PagePermissionDao pagePermissionDao = new PagePermissionDaoImpl();

        // --- Services ---
        AuditService auditService = new AuditServiceImpl(auditLogDao, appConfig);
        EmailService emailService = new EmailServiceImpl(appConfig);
        PasswordHasher passwordHasher = new PasswordHasher();

        UserService userService = new UserServiceImpl(appUserDao, auditService, emailService, passwordHasher, appConfig);
        AuthService authService = new AuthServiceImpl(appUserDao, auditService, emailService, passwordHasher, appConfig);
        ConnectionService connectionService = new ConnectionServiceImpl(guacConnectionDao, guacHistoryDao, guacUserDao, auditService);
        ReportService reportService = new ReportServiceImpl(guacHistoryDao, guacConnectionDao, guacUserDao, appUserDao);
        PermissionService permissionService = new PermissionServiceImpl(pagePermissionDao);

        // --- Register ---
        registry.put(AppUserDao.class, appUserDao);
        registry.put(AuditLogDao.class, auditLogDao);
        registry.put(GuacamoleUserDao.class, guacUserDao);
        registry.put(GuacamoleConnectionDao.class, guacConnectionDao);
        registry.put(GuacamoleConnectionHistoryDao.class, guacHistoryDao);
        registry.put(PagePermissionDao.class, pagePermissionDao);

        registry.put(AuditService.class, auditService);
        registry.put(EmailService.class, emailService);
        registry.put(UserService.class, userService);
        registry.put(AuthService.class, authService);
        registry.put(ConnectionService.class, connectionService);
        registry.put(ReportService.class, reportService);
        registry.put(PermissionService.class, permissionService);
        registry.put(PasswordHasher.class, passwordHasher);

        log.info("ServiceLocator initialized with {} components.", registry.size());
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Class<T> type) {
        Object service = registry.get(type);
        if (service == null) {
            throw new IllegalStateException("No service registered for: " + type.getName());
        }
        return (T) service;
    }
}
