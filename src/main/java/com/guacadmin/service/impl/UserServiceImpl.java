package com.guacadmin.service.impl;

import com.guacadmin.config.AppConfig;
import com.guacadmin.config.PasswordHasher;
import com.guacadmin.dao.AppUserDao;
import com.guacadmin.exception.AppException;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.EmailService;
import com.guacadmin.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final AppUserDao userDao;
    private final AuditService auditService;
    private final EmailService emailService;
    private final PasswordHasher passwordHasher;
    private final AppConfig config;

    public UserServiceImpl(AppUserDao userDao, AuditService auditService, EmailService emailService,
                           PasswordHasher passwordHasher, AppConfig config) {
        this.userDao = userDao;
        this.auditService = auditService;
        this.emailService = emailService;
        this.passwordHasher = passwordHasher;
        this.config = config;
    }

    @Override
    public AppUser createUser(AppUser user, String createdByUsername, String ipAddress) {
        if (userDao.existsByUsername(user.getUsername())) {
            throw new AppException("Username already exists: " + user.getUsername());
        }
        if (userDao.existsByEmail(user.getEmail())) {
            throw new AppException("Email already registered: " + user.getEmail());
        }
        user.setPasswordHash(passwordHasher.hash(user.getPasswordHash())); // raw password in field pre-save
        user.setEnabled(true);
        AppUser saved = userDao.save(user);
        auditService.log(null, createdByUsername, AuditLog.ActionType.USER_CREATE,
            user.getUsername(), ipAddress, null, "User created with role " + user.getRole());
        log.info("User '{}' created by '{}'", user.getUsername(), createdByUsername);
        return saved;
    }

    @Override
    public void updateUser(AppUser user, String updatedByUsername, String ipAddress) {
        userDao.findById(user.getId()).orElseThrow(() -> new AppException("User not found: " + user.getId()));
        userDao.update(user);
        auditService.log(null, updatedByUsername, AuditLog.ActionType.USER_UPDATE,
            user.getUsername(), ipAddress, null, "User updated");
    }

    @Override
    public void deleteUser(Long id, String deletedByUsername, String ipAddress) {
        AppUser user = userDao.findById(id).orElseThrow(() -> new AppException("User not found: " + id));
        userDao.delete(id);
        auditService.log(null, deletedByUsername, AuditLog.ActionType.USER_DELETE,
            user.getUsername(), ipAddress, null, "User deleted");
        log.info("User '{}' deleted by '{}'", user.getUsername(), deletedByUsername);
    }

    @Override
    public void lockUser(Long id, String adminUsername, String ipAddress) {
        AppUser user = userDao.findById(id).orElseThrow(() -> new AppException("User not found: " + id));
        LocalDateTime lockUntil = LocalDateTime.now().plusMinutes(config.getLockDurationMinutes());
        userDao.lockAccount(id, lockUntil);
        auditService.log(null, adminUsername, AuditLog.ActionType.USER_LOCK,
            user.getUsername(), ipAddress, null, "Manually locked by admin");
    }

    @Override
    public void unlockUser(Long id, String adminUsername, String ipAddress) {
        AppUser user = userDao.findById(id).orElseThrow(() -> new AppException("User not found: " + id));
        userDao.unlockAccount(id);
        auditService.log(null, adminUsername, AuditLog.ActionType.USER_UNLOCK,
            user.getUsername(), ipAddress, null, "Manually unlocked by admin");
    }

    @Override
    public void changePassword(Long id, String newPassword, String adminUsername, String ipAddress) {
        AppUser user = userDao.findById(id).orElseThrow(() -> new AppException("User not found: " + id));
        user.setPasswordHash(passwordHasher.hash(newPassword));
        userDao.update(user);
        auditService.log(id, adminUsername, AuditLog.ActionType.PASSWORD_CHANGE,
            user.getUsername(), ipAddress, null, "Password changed by admin");
    }

    @Override
    public void initiatePasswordReset(String email, String ipAddress) {
        userDao.findByEmail(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setPasswordResetToken(token);
            user.setPasswordResetTokenExpiry(LocalDateTime.now().plusHours(1));
            userDao.update(user);
            emailService.sendPasswordResetEmail(email, token, config.getAppBaseUrl());
            auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.PASSWORD_RESET_REQUEST,
                email, ipAddress, null, "Password reset requested");
        });
    }

    @Override
    public void completePasswordReset(String token, String newPassword) {
        AppUser user = userDao.findByPasswordResetToken(token)
            .orElseThrow(() -> new AppException("Invalid or expired reset token"));
        if (user.getPasswordResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new AppException("Reset token has expired");
        }
        user.setPasswordHash(passwordHasher.hash(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiry(null);
        userDao.update(user);
        auditService.log(user.getId(), user.getUsername(), AuditLog.ActionType.PASSWORD_CHANGE,
            user.getUsername(), null, null, "Password reset via email token");
    }

    @Override
    public Optional<AppUser> findById(Long id) { return userDao.findById(id); }

    @Override
    public Optional<AppUser> findByUsername(String username) { return userDao.findByUsername(username); }

    @Override
    public List<AppUser> findAll(int page, int pageSize) { return userDao.findAll(page, pageSize); }

    @Override
    public int countAll() { return userDao.countAll(); }
}
