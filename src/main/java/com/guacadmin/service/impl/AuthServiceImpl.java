package com.guacadmin.service.impl;

import com.guacadmin.config.AppConfig;
import com.guacadmin.config.PasswordHasher;
import com.guacadmin.dao.AppUserDao;
import com.guacadmin.dto.LoginResult;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.AuthService;
import com.guacadmin.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Optional;

public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    public static final String SESSION_USER_KEY = "loggedInUser";
    public static final String SESSION_ROLE_KEY = "userRole";

    private final AppUserDao userDao;
    private final AuditService auditService;
    private final EmailService emailService;
    private final PasswordHasher passwordHasher;
    private final AppConfig config;

    public AuthServiceImpl(AppUserDao userDao, AuditService auditService,
                           EmailService emailService, PasswordHasher passwordHasher, AppConfig config) {
        this.userDao = userDao;
        this.auditService = auditService;
        this.emailService = emailService;
        this.passwordHasher = passwordHasher;
        this.config = config;
    }

    @Override
    public LoginResult login(String username, String password, String ipAddress, String userAgent) {
        Optional<AppUser> opt = userDao.findByUsername(username);
        if (opt.isEmpty()) {
            auditService.log(null, null, AuditLog.ActionType.LOGIN_FAILURE, username, ipAddress, userAgent, "Unknown user");
            return LoginResult.failure(LoginResult.Status.INVALID_CREDENTIALS, "Invalid username or password");
        }

        AppUser user = opt.get();

        // Check lock status
        if (user.isAccountLocked()) {
            if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
                auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.LOGIN_FAILURE,
                    username, ipAddress, userAgent, "Account locked");
                return LoginResult.failure(LoginResult.Status.ACCOUNT_LOCKED,
                    "Account locked until " + user.getLockedUntil());
            } else {
                userDao.unlockAccount(user.getId());
                user.setAccountLocked(false);
            }
        }

        if (!user.isEnabled()) {
            return LoginResult.failure(LoginResult.Status.ACCOUNT_DISABLED, "Account is disabled");
        }

        if (!passwordHasher.verify(password, user.getPasswordHash())) {
            handleFailedLogin(user, ipAddress, userAgent);
            return LoginResult.failure(LoginResult.Status.INVALID_CREDENTIALS, "Invalid username or password");
        }

        // Success
        userDao.resetFailedAttempts(user.getId());
        userDao.updateLastLogin(user.getId());
        auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.LOGIN_SUCCESS,
            username, ipAddress, userAgent, "Login successful");

        log.info("User '{}' logged in from IP={}", username, ipAddress);
        return LoginResult.success(user.getUsername(), user.getRole().name());
    }

    @Override
    public void logout(String username, String ipAddress) {
        userDao.findByUsername(username).ifPresent(u ->
            auditService.log(u.getId(), u.getUsername(), AuditLog.ActionType.LOGOUT,
                username, ipAddress, null, "User logged out")
        );
        log.info("User '{}' logged out from IP={}", username, ipAddress);
    }

    @Override
    public AppUser.Role getRoleForSession(HttpSession session) {
        String role = (String) session.getAttribute(SESSION_ROLE_KEY);
        if (role == null) return null;
        try {
            return AppUser.Role.valueOf(role);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void handleFailedLogin(AppUser user, String ipAddress, String userAgent) {
        userDao.incrementFailedAttempts(user.getId());
        int attempts = user.getFailedLoginAttempts() + 1;

        auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.LOGIN_FAILURE,
            user.getUsername(), ipAddress, userAgent, "Failed attempt #" + attempts);

        if (attempts >= config.getMaxFailedAttempts()) {
            LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(config.getLockDurationMinutes());
            userDao.lockAccount(user.getId(), lockUntil);
            log.warn("Account '{}' locked after {} failed attempts until {}", user.getUsername(), attempts, lockUntil);
            emailService.sendAccountLockedEmail(user.getEmail(), user.getUsername());
            auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.USER_LOCK,
                user.getUsername(), ipAddress, userAgent, "Account locked after " + attempts + " failures");
        }
    }
}
